import type { Chapter, PaginatedQuestions, Question, QuestionAnswer } from './types';

/**
 * All calls go through the Vite dev proxy at /api (see vite.config.ts). The backend has no
 * CORS middleware and this project does not modify it, so the browser never talks to it
 * directly.
 */
const BASE = import.meta.env.VITE_API_BASE ?? '/api';

async function get<T>(path: string): Promise<T> {
  const response = await fetch(`${BASE}${path}`, {
    headers: { Accept: 'application/json' },
  });
  if (!response.ok) {
    throw new Error(`GET ${path} failed with ${response.status} ${response.statusText}`);
  }
  return (await response.json()) as T;
}

/**
 * `class_level` and `exam` are filtered server-side (the backend checks the chapter's subject is
 * on that exam's subject list), so the client never has to guess which chapters belong to NEET.
 */
export function listChapters(
  classLevel?: number | null,
  exam?: string | null,
): Promise<Chapter[]> {
  const params = new URLSearchParams();
  if (classLevel != null) params.set('class_level', String(classLevel));
  if (exam) params.set('exam', exam);
  const query = params.toString();
  return get<Chapter[]>(`/chapters${query ? `?${query}` : ''}`);
}

export function listChapterQuestions(
  chapterId: string,
  limit: number,
  offset: number,
): Promise<PaginatedQuestions> {
  return get<PaginatedQuestions>(
    `/chapters/${encodeURIComponent(chapterId)}/questions?limit=${limit}&offset=${offset}`,
  );
}

export function listConceptQuestions(
  conceptId: string,
  limit: number,
  offset: number,
): Promise<PaginatedQuestions> {
  return get<PaginatedQuestions>(
    `/concepts/${encodeURIComponent(conceptId)}/questions?limit=${limit}&offset=${offset}`,
  );
}

export function getQuestion(questionId: string): Promise<Question> {
  return get<Question>(`/questions/${encodeURIComponent(questionId)}`);
}

/**
 * The only endpoint that exposes correct answers and worked solutions. It is called after the
 * candidate submits, never while the paper is in progress.
 */
export function getQuestionAnswer(questionId: string): Promise<QuestionAnswer> {
  return get<QuestionAnswer>(`/questions/${encodeURIComponent(questionId)}/answer`);
}

/** Runs `tasks` with a bounded number in flight, preserving result order. */
export async function inPool<T, R>(
  items: T[],
  concurrency: number,
  worker: (item: T, index: number) => Promise<R>,
): Promise<R[]> {
  const results = new Array<R>(items.length);
  let cursor = 0;

  async function run(): Promise<void> {
    while (cursor < items.length) {
      const index = cursor++;
      results[index] = await worker(items[index], index);
    }
  }

  await Promise.all(
    Array.from({ length: Math.min(concurrency, items.length) }, () => run()),
  );
  return results;
}
