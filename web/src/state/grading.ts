import type { PaperQuestion, QuestionResult, TestSessionResult } from '../api/types';

/**
 * Shapes the server's marked paper for the score card.
 *
 * There is no marking in here any more, and that is the point. The browser used to fetch
 * the answer to every question and compare it itself, which meant the key existed on the
 * candidate's machine and the score was only as trustworthy as the tab it was computed
 * in. The server marks the paper now; this is presentation.
 */

export type RowStatus = 'CORRECT' | 'WRONG' | 'N/A';

export interface GradedRow {
  /** 1-based position in the paper. */
  number: number;
  question: PaperQuestion;
  /** The paper's own section, e.g. 'Physics'. Shown where a chapter used to be. */
  chapterTitle: string | null;
  selectedOptionId: string | null;
  selectedNumber: number | null;
  correctOptionId: string | null;
  correctNumber: number | null;
  status: RowStatus;
  explanation: string | null;
}

export interface Result {
  rows: GradedRow[];
  totalQuestions: number;
  attempted: number;
  correct: number;
  incorrect: number;
  score: number;
  maxScore: number;
  title: string | null;
}

const STATUS: Record<QuestionResult['status'], RowStatus> = {
  correct: 'CORRECT',
  wrong: 'WRONG',
  skipped: 'N/A',
};

/** The candidate-facing option number (1-4) for an option id. */
function optionNumber(row: QuestionResult, optionId: string | null): number | null {
  if (optionId === null) return null;
  const position = (row.options ?? []).findIndex((option) => option.id === optionId);
  return position === -1 ? null : position + 1;
}

function titleCase(section: string | null): string | null {
  if (!section) return null;
  return section.charAt(0).toUpperCase() + section.slice(1);
}

export function toResult(result: TestSessionResult): Result {
  const rows: GradedRow[] = result.review.map((row, index) => {
    const selectedOptionId = row.selected_option_ids[0] ?? null;
    const correctOptionId = row.correct_option_ids[0] ?? null;

    return {
      // `position` is the number printed on the original paper, which for a test drawn
      // from one subject of a larger one does not start at 1. The candidate is looking
      // at question 3 of 16, so number the rows by their order in this paper.
      number: index + 1,
      question: {
        position: row.position,
        section: row.section,
        question_id: row.question_id,
        question_type: 'mcq',
        question_text: row.question_text,
        options: row.options,
        difficulty: null,
        figures: row.figures,
      },
      chapterTitle: titleCase(row.section),
      selectedOptionId,
      selectedNumber: optionNumber(row, selectedOptionId),
      correctOptionId,
      correctNumber: optionNumber(row, correctOptionId),
      status: STATUS[row.status],
      explanation: row.explanation,
    };
  });

  return {
    rows,
    totalQuestions: result.total_questions,
    attempted: result.correct_count + result.wrong_count,
    correct: result.correct_count,
    incorrect: result.wrong_count,
    score: result.score,
    maxScore: result.max_score,
    title: result.title,
  };
}
