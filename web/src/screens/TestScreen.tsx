import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { AppFooter, BrandHeader, TopStrip } from '../components/Chrome';
import { CandidateBand } from '../components/CandidateBand';
import { Legend } from '../components/Legend';
import { Palette } from '../components/Palette';
import { QuestionPane } from '../components/QuestionPane';
import { Instructions } from './Instructions';
import { ExamSummary } from './ExamSummary';
import { ScoreCard } from './ScoreCard';
import {
  ApiError,
  claimHandoff,
  claimedSitting,
  getResult,
  submitSession,
} from '../api/client';
import type { TestSession, TestSessionResult } from '../api/types';
import { toResult, type Result } from '../state/grading';
import { useAnswerSheet } from '../state/answerSheet';
import {
  pendingSaveFor,
  restoreTestState,
  useTestState,
  type TestAction,
} from '../state/testState';
import { CODE_LENGTH } from './CodeEntry';

type Phase = 'instructions' | 'test' | 'summary' | 'submitting' | 'score';

function StatusPage({
  title,
  detail,
  spinner = false,
  children,
}: {
  title: string;
  detail?: string;
  spinner?: boolean;
  children?: React.ReactNode;
}): JSX.Element {
  return (
    <div className="status-page">
      {spinner ? <div className="spinner" /> : null}
      <h1 className="status-page__title">{title}</h1>
      {detail ? <p className="status-page__detail">{detail}</p> : null}
      {children}
    </div>
  );
}

function Frame({
  onHome,
  children,
}: {
  onHome: () => void;
  children: React.ReactNode;
}): JSX.Element {
  return (
    <div className="app-shell">
      <TopStrip onHome={onHome} />
      <BrandHeader />
      <main>{children}</main>
      <AppFooter />
    </div>
  );
}

/**
 * Opens the sitting a handoff code refers to.
 *
 * The paper is not built here. It is a real sitting the student started in the Jeene app,
 * with a clock already running, and claiming the code is what lets this browser join it.
 */
export function TestRoute(): JSX.Element {
  const { code = '' } = useParams();
  const navigate = useNavigate();
  const upper = code.toUpperCase();

  const [session, setSession] = useState<TestSession | null>(null);
  const [finished, setFinished] = useState<TestSessionResult | null>(null);
  const [error, setError] = useState<string | null>(null);

  const validCode = /^[A-Z0-9]+$/.test(upper) && upper.length === CODE_LENGTH;

  useEffect(() => {
    if (!validCode) return;
    let cancelled = false;

    claimHandoff(upper)
      .then((claimed) => {
        if (cancelled) return;
        if (claimed.submitted_at !== null && claimed.web_token) {
          // Nothing left to sit; go straight to the marks.
          return getResult(claimed.session_id, claimed.web_token).then((result) => {
            if (!cancelled) setFinished(result);
          });
        }
        setSession(claimed);
        return undefined;
      })
      .catch(async (cause: unknown) => {
        if (cancelled) return;
        // A submitted paper refuses a fresh claim. If this browser is the one that sat
        // it, show the score card rather than telling the candidate their code is spent.
        const held = claimedSitting(upper);
        if (held !== null) {
          try {
            const result = await getResult(held.sessionId, held.token);
            if (!cancelled) setFinished(result);
            return;
          } catch {
            /* fall through to the original error */
          }
        }
        if (!cancelled) {
          setError(
            cause instanceof ApiError
              ? cause.message
              : 'Could not reach Jeene. Check your internet connection and try again.',
          );
        }
      });

    return () => {
      cancelled = true;
    };
  }, [upper, validCode]);

  const goHome = (): void => navigate('/');

  if (!validCode) {
    return (
      <Frame onHome={goHome}>
        <StatusPage
          title="That test code doesn't look right"
          detail={`A Jeene test code is ${CODE_LENGTH} letters and numbers. Go back and enter the code shown in your app.`}
        >
          <div style={{ marginTop: 22 }}>
            <button type="button" className="pill-button pill-button--blue" onClick={goHome}>
              Enter code again
            </button>
          </div>
        </StatusPage>
      </Frame>
    );
  }

  if (error !== null) {
    return (
      <Frame onHome={goHome}>
        <StatusPage title="This test could not be opened" detail={error}>
          <div style={{ marginTop: 22, display: 'flex', gap: 12, justifyContent: 'center' }}>
            <button
              type="button"
              className="pill-button pill-button--green"
              onClick={() => window.location.reload()}
            >
              Try again
            </button>
            <button type="button" className="pill-button pill-button--ghost" onClick={goHome}>
              Enter a different code
            </button>
          </div>
        </StatusPage>
      </Frame>
    );
  }

  if (finished !== null) {
    return (
      <Frame onHome={goHome}>
        <ScoreCard result={toResult(finished)} onBack={goHome} />
      </Frame>
    );
  }

  if (session === null) {
    return (
      <Frame onHome={goHome}>
        <StatusPage title="Opening your test" detail="Fetching your question paper…" spinner />
      </Frame>
    );
  }

  return <TestSitting session={session} key={session.session_id} />;
}

function ChevronIcon({ direction }: { direction: 'left' | 'right' }): JSX.Element {
  return (
    <svg width="14" height="14" viewBox="0 0 16 16" aria-hidden="true">
      <path d={direction === 'right' ? 'M5 2l6 6-6 6z' : 'M11 2L5 8l6 6z'} fill="#fff" />
    </svg>
  );
}

/** Seconds left, from the server's expiry rather than from counted ticks. */
function secondsUntil(iso: string): number {
  return Math.max(0, Math.floor((new Date(iso).getTime() - Date.now()) / 1000));
}

function TestSitting({ session }: { session: TestSession }): JSX.Element {
  const navigate = useNavigate();
  const questions = session.paper;
  const token = session.web_token ?? '';

  const [phase, setPhase] = useState<Phase>('instructions');
  const [language, setLanguage] = useState('English');
  const [paletteOpen, setPaletteOpen] = useState(true);
  const [remaining, setRemaining] = useState(() => secondsUntil(session.expires_at));
  const [result, setResult] = useState<Result | null>(null);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const submitting = useRef(false);

  const sheet = useAnswerSheet(session.session_id, token || null);

  // Papers carry a section per question ('physics'); show what this paper actually spans
  // rather than assuming the first question speaks for all of it.
  const subjectName = useMemo(() => {
    const sections = [...new Set(questions.map((q) => q.section).filter(Boolean))] as string[];
    if (sections.length === 0) return 'All Sections';
    if (sections.length > 1) return 'All Sections';
    return sections[0].charAt(0).toUpperCase() + sections[0].slice(1);
  }, [questions]);

  // The sitting may already have answers on it — from the phone, or from this browser
  // before a refresh — so the palette and the radios start where the candidate left off.
  const initial = useMemo(() => {
    const marked = new Set(session.marked_for_review);
    return restoreTestState(
      questions.length,
      questions.map((question) => session.responses[question.question_id]?.[0] ?? null),
      questions.map((question) => marked.has(question.question_id)),
    );
  }, [questions, session.responses, session.marked_for_review]);

  const { state, counts, dispatch } = useTestState(initial);

  /** Applies an action on screen and mirrors whatever it saved to the server's sheet. */
  const act = useCallback(
    (action: TestAction): void => {
      const pending = pendingSaveFor(state, action);
      dispatch(action);
      if (pending === null) return;
      const question = questions[pending.index];
      if (question === undefined) return;
      sheet.push({
        questionId: question.question_id,
        selectedOptionIds: pending.selected === null ? [] : [pending.selected],
        markedForReview: pending.marked,
      });
    },
    [state, dispatch, questions, sheet],
  );

  const runSubmit = useCallback(async (): Promise<void> => {
    if (submitting.current) return;
    submitting.current = true;
    setPhase('submitting');
    setSubmitError(null);
    try {
      // Answers still in the queue are answers the candidate believes they gave, so the
      // sheet has to land before the paper is marked.
      await sheet.flush();
      setResult(toResult(await submitSession(session.session_id, token)));
      setPhase('score');
    } catch (cause) {
      submitting.current = false;
      setSubmitError(
        cause instanceof ApiError
          ? cause.message
          : 'We could not submit your paper. Check your connection — your answers are safe.',
      );
      setPhase('summary');
    }
  }, [sheet, session.session_id, token]);

  // Wall-clock against the server's expiry, so a throttled background tab cannot hand
  // back minutes on a three-hour paper.
  useEffect(() => {
    if (phase !== 'test' && phase !== 'summary' && phase !== 'instructions') return;
    const tick = (): void => setRemaining(secondsUntil(session.expires_at));
    tick();
    const timer = window.setInterval(tick, 250);
    return () => window.clearInterval(timer);
  }, [phase, session.expires_at]);

  useEffect(() => {
    if (remaining === 0 && phase !== 'submitting' && phase !== 'score') void runSubmit();
  }, [remaining, phase, runSubmit]);

  // Closing the tab mid-paper does not lose saved answers — they are on the server — but
  // it does leave the paper unsubmitted, which is worth a warning.
  useEffect(() => {
    if (phase !== 'test' && phase !== 'summary') return;
    const warn = (event: BeforeUnloadEvent): void => {
      event.preventDefault();
      event.returnValue = '';
    };
    window.addEventListener('beforeunload', warn);
    return () => window.removeEventListener('beforeunload', warn);
  }, [phase]);

  useEffect(() => {
    document.title = phase === 'score' ? `Score card — ${session.title}` : session.title;
  }, [phase, session.title]);

  const goHome = (): void => {
    if (phase === 'test' || phase === 'summary') {
      const leave = window.confirm(
        'Leaving now will not submit this paper. Your saved answers are kept, and you can ' +
          'come back to it from the Jeene app. Continue?',
      );
      if (!leave) return;
    }
    navigate('/');
  };

  if (phase === 'instructions') {
    return (
      <Frame onHome={goHome}>
        <Instructions
          title={session.title}
          minutes={session.duration_minutes ?? Math.ceil(remaining / 60)}
          questionCount={questions.length}
          marksCorrect={session.marks_correct}
          marksWrong={session.marks_wrong}
          remainingSeconds={remaining}
          language={language}
          onLanguageChange={setLanguage}
          onBegin={() => setPhase('test')}
        />
      </Frame>
    );
  }

  const band = (
    <CandidateBand
      candidateName={session.candidate_name ?? 'Jeene Candidate'}
      examName={session.title}
      subjectName={subjectName}
      remainingSeconds={remaining}
      language={language}
      onLanguageChange={setLanguage}
    />
  );

  const shell = (children: React.ReactNode): JSX.Element => (
    <div className="app-shell">
      <TopStrip onHome={goHome} />
      <BrandHeader />
      {band}
      <main>{children}</main>
      <AppFooter />
    </div>
  );

  if (phase === 'submitting') {
    return shell(
      <StatusPage
        title="Submitting your paper"
        detail={
          sheet.pendingCount > 0
            ? `Making sure your last ${sheet.pendingCount} answer(s) are saved…`
            : 'Marking your paper…'
        }
        spinner
      />,
    );
  }

  if (phase === 'score' && result !== null) {
    return shell(<ScoreCard result={result} onBack={() => navigate('/')} />);
  }

  if (phase === 'summary') {
    return shell(
      <>
        {submitError ? <p className="submit-error">{submitError}</p> : null}
        <ExamSummary
          total={questions.length}
          counts={counts}
          onConfirm={() => void runSubmit()}
          onCancel={() => setPhase('test')}
        />
      </>,
    );
  }

  const current = state.current;
  const question = questions[current];
  const questionState = state.questions[current];
  const isLast = current === questions.length - 1;

  return shell(
    <div className="test-body">
      <div className="test-body__question">
        {sheet.struggling ? (
          <p className="save-warning" role="status">
            Trouble reaching Jeene — your last answers are queued and will be saved
            automatically. Don't close this tab.
          </p>
        ) : null}

        <QuestionPane
          question={question}
          index={current}
          selected={questionState.selected}
          onSelect={(optionId) => act({ type: 'select', optionId })}
        />

        <div className="answer-actions">
          <button
            type="button"
            className="pill-button pill-button--green"
            onClick={() => act({ type: 'saveNext' })}
          >
            Save &amp; Next
          </button>
          <button
            type="button"
            className="pill-button pill-button--ghost"
            onClick={() => act({ type: 'clear' })}
          >
            Clear
          </button>
          <button
            type="button"
            className="pill-button pill-button--amber"
            onClick={() => act({ type: 'saveMarkNext' })}
          >
            Save &amp; Mark for Review
          </button>
          <button
            type="button"
            className="pill-button pill-button--blue"
            onClick={() => act({ type: 'markNext' })}
          >
            Mark for Review &amp; Next
          </button>
        </div>

        <div className="nav-actions">
          <button
            type="button"
            className="pill-button pill-button--ghost"
            disabled={current === 0}
            onClick={() => act({ type: 'back' })}
          >
            &lt;&lt; Back
          </button>
          <button
            type="button"
            className="pill-button pill-button--ghost"
            disabled={isLast}
            onClick={() => act({ type: 'next' })}
          >
            Next &gt;&gt;
          </button>
          <div className="nav-actions__spacer" />
          <button
            type="button"
            className="pill-button pill-button--green"
            onClick={() => setPhase('summary')}
          >
            Submit
          </button>
        </div>
      </div>

      <button
        type="button"
        className="test-body__handle"
        onClick={() => setPaletteOpen(!paletteOpen)}
        title={paletteOpen ? 'Collapse the question palette' : 'Show the question palette'}
        aria-expanded={paletteOpen}
      >
        <ChevronIcon direction={paletteOpen ? 'right' : 'left'} />
      </button>

      <div
        className={`test-body__palette${paletteOpen ? '' : ' test-body__palette--collapsed'}`}
      >
        <Legend counts={counts} />
        <Palette
          questions={state.questions}
          current={current}
          onSelect={(index) => act({ type: 'goto', index })}
        />
      </div>
    </div>,
  );
}
