import { getQuestionAnswer, inPool } from '../api/client';
import type { Question } from '../api/types';
import type { QuestionState } from './testState';

export const MARKS_CORRECT = 4;
export const MARKS_INCORRECT = -1;

export type RowStatus = 'CORRECT' | 'WRONG' | 'N/A';

export interface GradedRow {
  /** 1-based position in the paper. */
  number: number;
  question: Question;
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
}

function optionNumber(question: Question, optionId: string | null): number | null {
  if (optionId === null) return null;
  const position = (question.options ?? []).findIndex((option) => option.id === optionId);
  return position === -1 ? null : position + 1;
}

/**
 * Grades the paper against the backend's reveal endpoint. The reveal endpoint is deliberately the
 * only place answers exist, so it is called here — after submission — and never during the test.
 */
export async function gradePaper(
  questions: Question[],
  states: QuestionState[],
  chapterTitleOf: (questionId: string) => string | null,
  onProgress?: (done: number, total: number) => void,
): Promise<Result> {
  let completed = 0;

  const answers = await inPool(questions, 8, async (question) => {
    try {
      return await getQuestionAnswer(question.question_id);
    } catch {
      // A single failed reveal must not sink the whole score card.
      return null;
    } finally {
      completed += 1;
      onProgress?.(completed, questions.length);
    }
  });

  const rows: GradedRow[] = questions.map((question, index) => {
    const answer = answers[index];
    const selectedOptionId = states[index]?.saved ?? null;
    const correctOptionId = answer?.correct_option_ids[0] ?? null;

    let status: RowStatus = 'N/A';
    if (selectedOptionId !== null && correctOptionId !== null) {
      status = selectedOptionId === correctOptionId ? 'CORRECT' : 'WRONG';
    }

    return {
      number: index + 1,
      question,
      chapterTitle: chapterTitleOf(question.question_id),
      selectedOptionId,
      selectedNumber: optionNumber(question, selectedOptionId),
      correctOptionId,
      correctNumber: optionNumber(question, correctOptionId),
      status,
      explanation: answer?.explanation?.text ?? null,
    };
  });

  const correct = rows.filter((row) => row.status === 'CORRECT').length;
  const incorrect = rows.filter((row) => row.status === 'WRONG').length;

  return {
    rows,
    totalQuestions: questions.length,
    attempted: rows.filter((row) => row.selectedOptionId !== null).length,
    correct,
    incorrect,
    score: correct * MARKS_CORRECT + incorrect * MARKS_INCORRECT,
  };
}
