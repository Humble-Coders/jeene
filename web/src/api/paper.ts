import { inPool, listChapterQuestions, listChapters, listConceptQuestions } from './client';
import type { Chapter, Question } from './types';
import { createRng, hashSeed } from '../lib/rng';

/**
 * Everything about a paper that the phone app will eventually put in the link. Today only the
 * code is required; every other field has a default, so `/t/ABC123` alone yields a full paper.
 *
 *   /t/{code}?class=11&examId=neet&chapters=phy_11_ch4&concepts=phy_11_ch4_inertia_first_law_statement
 *            &count=75&minutes=180&types=pyq,mcq
 *            &exam=NEET-UG%20Mock&subject=Physics&candidate=Sharnya%20Goel
 *
 * `examId`/`class` narrow which chapters the backend returns; `exam`/`subject` are display text.
 */
export interface PaperConfig {
  code: string;
  /** Backend filters, applied by GET /chapters. */
  classLevel: number | null;
  examId: string | null;
  chapterIds: string[] | null;
  conceptIds: string[] | null;
  questionTypes: string[] | null;
  count: number;
  minutes: number;
  examName: string;
  /** null means "derive it from the content that actually came back". */
  subjectName: string | null;
  candidateName: string;
}

export interface Paper {
  config: PaperConfig;
  questions: Question[];
  /** Resolved display subject, from `subject` or derived from the chapters used. */
  subjectName: string;
  /** Chapter title by node id. */
  chapterTitles: Record<string, string>;
  /** Which chapter each question came from, by question id. */
  chapterOfQuestion: Record<string, string>;
}

export const DEFAULTS = {
  count: 75,
  minutes: 180,
  examName: 'Jeene Mock Test',
  candidateName: 'Jeene Candidate',
};

const MAX_PAGE = 100; // the backend caps `limit` at 100

export function parsePaperConfig(code: string, params: URLSearchParams): PaperConfig {
  const list = (key: string): string[] | null => {
    const raw = params.get(key);
    if (!raw) return null;
    const values = raw
      .split(',')
      .map((value) => value.trim())
      .filter(Boolean);
    return values.length > 0 ? values : null;
  };

  const number = (key: string, fallback: number, min: number, max: number): number => {
    const raw = params.get(key);
    if (raw === null) return fallback;
    const parsed = Number.parseInt(raw, 10);
    if (Number.isNaN(parsed)) return fallback;
    return Math.min(max, Math.max(min, parsed));
  };

  const classRaw = params.get('class');
  const classLevel = classRaw === null ? null : Number.parseInt(classRaw, 10);

  return {
    code: code.toUpperCase(),
    classLevel: classLevel === null || Number.isNaN(classLevel) ? null : classLevel,
    examId: params.get('examId'),
    chapterIds: list('chapters'),
    conceptIds: list('concepts'),
    questionTypes: list('types'),
    count: number('count', DEFAULTS.count, 1, 200),
    minutes: number('minutes', DEFAULTS.minutes, 1, 600),
    examName: params.get('exam') ?? DEFAULTS.examName,
    subjectName: params.get('subject'),
    candidateName: params.get('candidate') ?? DEFAULTS.candidateName,
  };
}

/** A stable identity for a config, so the seed changes when the paper definition changes. */
function seedFor(config: PaperConfig): number {
  return hashSeed(
    [
      config.code,
      config.classLevel ?? '*',
      config.examId ?? '*',
      (config.chapterIds ?? ['*']).join('|'),
      (config.conceptIds ?? ['*']).join('|'),
      (config.questionTypes ?? ['*']).join('|'),
      config.count,
    ].join('::'),
  );
}

function matchesType(question: Question, config: PaperConfig): boolean {
  return (
    (question.options?.length ?? 0) > 0 &&
    (config.questionTypes === null || config.questionTypes.includes(question.question_type))
  );
}

/** Uses `subject_name` from the API rather than hardcoding what the content happens to be. */
function deriveSubjectName(chapters: Chapter[], usedChapterIds: string[]): string {
  const used = chapters.filter((chapter) => usedChapterIds.includes(chapter.node_id));
  const source = used.length > 0 ? used : chapters;
  if (source.length === 0) return 'Mock Test';

  const subjects = [...new Set(source.map((c) => c.subject_name ?? c.subject ?? '').filter(Boolean))];
  const classes = [...new Set(source.map((c) => c.class_level).filter((c): c is number => c != null))];
  const subject = subjects.length === 1 ? subjects[0] : 'Combined';

  if (source.length === 1) return `${subject}, ${source[0].title}`;
  if (classes.length === 1) return `${subject}, Class ${classes[0]} Full Syllabus`;
  return `${subject} Full Syllabus`;
}

/**
 * Builds a paper from the real content API. There is no test/paper endpoint in the backend, so
 * the paper is assembled here.
 *
 * With `concepts`, questions come straight from GET /concepts/{id}/questions — precise, and it
 * cannot miss a concept the way a random chapter window could. Otherwise one seeded random
 * window per chapter is taken and shuffled down to `count`.
 */
export async function buildPaper(
  config: PaperConfig,
  onProgress?: (message: string) => void,
): Promise<Paper> {
  const rng = createRng(seedFor(config));

  onProgress?.('Loading syllabus…');
  const allChapters = await listChapters(config.classLevel, config.examId);
  const chapters = config.chapterIds
    ? config.chapterIds
        .map((id) => allChapters.find((chapter) => chapter.node_id === id))
        .filter((chapter): chapter is Chapter => chapter !== undefined)
    : allChapters;

  if (chapters.length === 0) {
    throw new Error(
      config.chapterIds
        ? 'No chapters matched this test code. They may not be published yet.'
        : 'No published chapters are available for this test code yet.',
    );
  }

  const chapterTitles: Record<string, string> = {};
  const chapterOfQuestion: Record<string, string> = {};
  for (const chapter of chapters) chapterTitles[chapter.node_id] = chapter.title;

  // Chapter lookup for a question, via the concept ids the API now returns.
  const chapterForConcept = (conceptIds: string[]): string | undefined =>
    chapters.find((chapter) =>
      conceptIds.some((conceptId) => conceptId.startsWith(`${chapter.node_id}_`)),
    )?.node_id;

  onProgress?.('Preparing your question paper…');
  const pool: Question[] = [];

  if (config.conceptIds) {
    const pages = await inPool(config.conceptIds, 6, async (conceptId) => {
      try {
        return (await listConceptQuestions(conceptId, MAX_PAGE, 0)).items;
      } catch {
        return []; // an unpublished or misspelt concept shouldn't sink the paper
      }
    });
    for (const items of pages) {
      for (const question of items) {
        if (!matchesType(question, config)) continue;
        const chapterId = chapterForConcept(question.concept_ids);
        if (chapterId) chapterOfQuestion[question.question_id] = chapterId;
        pool.push(question);
      }
    }
  } else {
    const totals = await inPool(chapters, 6, async (chapter) => {
      const page = await listChapterQuestions(chapter.node_id, 1, 0);
      return { chapter, total: page.total };
    });

    const available = totals.filter((entry) => entry.total > 0);
    if (available.length === 0) {
      throw new Error('No questions are available for this test code yet.');
    }

    // Ask each chapter for more than its fair share, so the final shuffle has slack when some
    // chapters are short or a type filter thins the pool out.
    const perChapter = Math.ceil((config.count / available.length) * 1.6);

    const windows = await inPool(available, 6, async ({ chapter, total }) => {
      const limit = Math.min(MAX_PAGE, total);
      const offset = rng.int(Math.max(1, total - limit + 1));
      const page = await listChapterQuestions(chapter.node_id, limit, offset);
      return { chapter, items: page.items };
    });

    for (const { chapter, items } of windows) {
      const usable = items.filter((question) => matchesType(question, config));
      for (const question of rng.shuffle(usable).slice(0, perChapter)) {
        chapterOfQuestion[question.question_id] = chapter.node_id;
        pool.push(question);
      }
    }
  }

  // The same question can be tagged to several requested concepts.
  const unique = [...new Map(pool.map((q) => [q.question_id, q])).values()];

  if (unique.length === 0) {
    throw new Error('No questions matched this test code. Check the chapter, concept, or type filters.');
  }

  const questions = rng.shuffle(unique).slice(0, config.count);
  const usedChapterIds = [
    ...new Set(questions.map((q) => chapterOfQuestion[q.question_id]).filter(Boolean)),
  ];

  return {
    config,
    questions,
    subjectName: config.subjectName ?? deriveSubjectName(chapters, usedChapterIds),
    chapterTitles,
    chapterOfQuestion,
  };
}
