import { useCallback, useEffect, useRef, useState } from 'react';
import { saveResponse } from '../api/client';

/**
 * Keeps the server's answer sheet in step with what the candidate has saved.
 *
 * Every "Save", "Mark" and "Clear" is written to the server, because the paper may be
 * three hours long and a browser that dies at minute 170 must not take the answers with
 * it. Nothing here is graded — the sheet holds drafts, and the marking happens once, at
 * submission.
 *
 * Two properties matter more than speed:
 *
 *  - **Latest wins.** A candidate flicking between options must not generate a queue of
 *    writes that land out of order and leave the sheet showing an answer they abandoned.
 *    Only the most recent value per question is ever in flight or pending.
 *  - **Nothing is dropped silently.** A failed write is retried, and until the queue
 *    drains the UI can say so and submission waits, so nobody submits a paper whose
 *    answers never arrived.
 */

export interface PendingWrite {
  questionId: string;
  selectedOptionIds: string[] | null;
  markedForReview: boolean;
}

const RETRY_DELAYS_MS = [500, 1500, 4000, 8000];

export interface AnswerSheet {
  /** Queue the latest value for a question. */
  push: (write: PendingWrite) => void;
  /** Resolves once every queued write has landed. Rejects if the queue cannot drain. */
  flush: () => Promise<void>;
  /** Questions whose latest value has not reached the server yet. */
  pendingCount: number;
  /** True once writes have been failing long enough to be worth telling the candidate. */
  struggling: boolean;
}

export function useAnswerSheet(sessionId: string | null, token: string | null): AnswerSheet {
  // Refs, not state: the queue is mutated from timers and effects, and re-rendering on
  // every keystroke-speed change would be pointless churn.
  const queue = useRef(new Map<string, PendingWrite>());
  const running = useRef(false);
  const failures = useRef(0);
  const waiters = useRef<Array<{ resolve: () => void; reject: (cause: Error) => void }>>([]);

  const [pendingCount, setPendingCount] = useState(0);
  const [struggling, setStruggling] = useState(false);

  const settle = useCallback((cause: Error | null): void => {
    const pending = waiters.current;
    waiters.current = [];
    for (const waiter of pending) {
      if (cause) waiter.reject(cause);
      else waiter.resolve();
    }
  }, []);

  const drain = useCallback(async (): Promise<void> => {
    if (running.current || sessionId === null || token === null) return;
    running.current = true;

    try {
      while (queue.current.size > 0) {
        const [questionId, write] = queue.current.entries().next().value as [string, PendingWrite];
        try {
          await saveResponse(
            sessionId,
            token,
            questionId,
            write.selectedOptionIds,
            write.markedForReview,
          );
          // Only drop the entry if it is still the value we just wrote. If the candidate
          // changed their answer mid-request, the newer value stays queued.
          if (queue.current.get(questionId) === write) queue.current.delete(questionId);
          failures.current = 0;
          setStruggling(false);
        } catch (cause) {
          failures.current += 1;
          if (failures.current > RETRY_DELAYS_MS.length) {
            // Out of patience: hand the failure to anyone waiting on a flush (submission
            // does) and stop spinning. A later push starts the cycle again.
            setStruggling(true);
            settle(cause instanceof Error ? cause : new Error('Could not save your answers'));
            return;
          }
          setStruggling(failures.current > 1);
          await new Promise((resolve) =>
            window.setTimeout(resolve, RETRY_DELAYS_MS[failures.current - 1]),
          );
        } finally {
          setPendingCount(queue.current.size);
        }
      }
      settle(null);
    } finally {
      running.current = false;
      setPendingCount(queue.current.size);
    }
  }, [sessionId, token, settle]);

  const push = useCallback(
    (write: PendingWrite): void => {
      queue.current.set(write.questionId, write);
      setPendingCount(queue.current.size);
      void drain();
    },
    [drain],
  );

  const flush = useCallback((): Promise<void> => {
    if (queue.current.size === 0 && !running.current) return Promise.resolve();
    return new Promise<void>((resolve, reject) => {
      waiters.current.push({ resolve, reject });
      // Failures may have exhausted the retries and stopped the loop; a flush is a fresh
      // reason to try, so reset the count rather than rejecting on stale history.
      failures.current = 0;
      void drain();
    });
  }, [drain]);

  // A queue that stalled while the tab was hidden should get another go on return, and
  // coming back online is the clearest possible signal to retry.
  useEffect(() => {
    const retry = (): void => {
      if (queue.current.size > 0) {
        failures.current = 0;
        void drain();
      }
    };
    window.addEventListener('online', retry);
    document.addEventListener('visibilitychange', retry);
    return () => {
      window.removeEventListener('online', retry);
      document.removeEventListener('visibilitychange', retry);
    };
  }, [drain]);

  return { push, flush, pendingCount, struggling };
}
