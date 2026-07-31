import type { TestSession, TestSessionResult } from './types';

/**
 * The browser client talks to exactly one part of the backend: a sitting it was handed.
 *
 * There is no sign-in here and no content browsing. A student starts a paper in the Jeene
 * app, the app shows a six-character code, and claiming that code returns both the paper
 * and a `web_token` that authorises this browser for that one sitting. Everything after
 * the claim carries the token in `X-Test-Token`.
 *
 * In development requests go through the Vite proxy at /api; in production
 * VITE_API_BASE points straight at the backend, which allows this origin by CORS.
 */
const BASE = import.meta.env.VITE_API_BASE ?? '/api';

/**
 * The token lives in sessionStorage, keyed by session: a refresh mid-paper must not lose
 * the sitting, but it is scoped to the tab and gone when the tab closes, which is the
 * right lifetime for a shared or lab computer.
 */
const tokenKey = (sessionId: string): string => `jeene.testToken.${sessionId}`;

export function rememberToken(sessionId: string, token: string): void {
  try {
    window.sessionStorage.setItem(tokenKey(sessionId), token);
  } catch {
    // Private browsing can refuse storage. The sitting still works for this page view.
  }
}

export function recallToken(sessionId: string): string | null {
  try {
    return window.sessionStorage.getItem(tokenKey(sessionId));
  } catch {
    return null;
  }
}

export function forgetToken(sessionId: string): void {
  try {
    window.sessionStorage.removeItem(tokenKey(sessionId));
  } catch {
    /* nothing to clean up */
  }
}

/**
 * Which sitting a code opened.
 *
 * A code cannot be claimed once its paper is submitted, so a candidate who refreshes the
 * score page would otherwise be told their code is spent and lose the marks they just
 * earned. Remembering the sitting lets the page go straight to the result instead.
 */
const sessionKey = (code: string): string => `jeene.session.${code.toUpperCase()}`;

export function rememberSession(code: string, sessionId: string): void {
  try {
    window.sessionStorage.setItem(sessionKey(code), sessionId);
  } catch {
    /* storage refused; the current page view still holds the session in memory */
  }
}

export function recallSession(code: string): string | null {
  try {
    return window.sessionStorage.getItem(sessionKey(code));
  } catch {
    return null;
  }
}

export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
  ) {
    super(message);
    this.name = 'ApiError';
  }
}

async function request<T>(
  path: string,
  { method = 'GET', token, body }: { method?: string; token?: string; body?: unknown } = {},
): Promise<T> {
  const headers: Record<string, string> = { Accept: 'application/json' };
  if (token) headers['X-Test-Token'] = token;
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  const response = await fetch(`${BASE}${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  });

  if (!response.ok) {
    // The backend's `detail` is written for students ("This paper has already been
    // submitted"), so prefer it over an HTTP status nobody can act on.
    let detail = '';
    try {
      detail = ((await response.json()) as { detail?: string }).detail ?? '';
    } catch {
      /* not every error body is JSON */
    }
    throw new ApiError(response.status, detail || `Request failed (${response.status})`);
  }
  return (await response.json()) as T;
}

/**
 * Exchange a handoff code for the sitting it belongs to. Needs no sign-in — the code is
 * the credential, and it is rate limited server-side so guessing is futile.
 *
 * Claiming twice returns the same sitting and the same token, so a refresh on the way in
 * cannot lock a student out of a paper whose clock is already running.
 */
export async function claimHandoff(code: string): Promise<TestSession> {
  const session = await request<TestSession>(`/tests/handoff/${encodeURIComponent(code)}`, {
    method: 'POST',
  });
  if (session.web_token) rememberToken(session.session_id, session.web_token);
  rememberSession(code, session.session_id);
  return session;
}

/**
 * The sitting this browser already claimed with `code`, if it still holds the token.
 * Used when a fresh claim is refused — typically because the paper has been submitted.
 */
export function claimedSitting(code: string): { sessionId: string; token: string } | null {
  const sessionId = recallSession(code);
  if (sessionId === null) return null;
  const token = recallToken(sessionId);
  return token === null ? null : { sessionId, token };
}

export function getSession(sessionId: string, token: string): Promise<TestSession> {
  return request<TestSession>(`/tests/sessions/${encodeURIComponent(sessionId)}`, { token });
}

/**
 * Write one answer to the server's answer sheet. This is a draft, not an attempt: the
 * student may come back and change it, and nothing is marked until the paper is submitted.
 */
export function saveResponse(
  sessionId: string,
  token: string,
  questionId: string,
  selectedOptionIds: string[] | null,
  markedForReview: boolean,
): Promise<unknown> {
  return request(
    `/tests/sessions/${encodeURIComponent(sessionId)}/responses/${encodeURIComponent(questionId)}`,
    {
      method: 'PUT',
      token,
      body: {
        selected_option_ids: selectedOptionIds,
        marked_for_review: markedForReview,
      },
    },
  );
}

/** Ends the sitting. The server marks it, so the browser never sees an answer key early. */
export function submitSession(sessionId: string, token: string): Promise<TestSessionResult> {
  return request<TestSessionResult>(`/tests/sessions/${encodeURIComponent(sessionId)}/submit`, {
    method: 'POST',
    token,
  });
}

/** The score card for an already-submitted sitting, so a refresh on it is harmless. */
export function getResult(sessionId: string, token: string): Promise<TestSessionResult> {
  return request<TestSessionResult>(`/tests/sessions/${encodeURIComponent(sessionId)}/result`, {
    token,
  });
}
