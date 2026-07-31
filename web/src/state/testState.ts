import { useCallback, useMemo, useReducer } from 'react';

export type QuestionStatus =
  | 'not_visited'
  | 'not_answered'
  | 'answered'
  | 'marked'
  | 'answered_marked';

export interface QuestionState {
  visited: boolean;
  /** The radio currently selected on screen. Discarded on navigation unless saved. */
  selected: string | null;
  /** The saved response — the only thing that counts as an attempt. */
  saved: string | null;
  marked: boolean;
}

export interface TestState {
  current: number;
  questions: QuestionState[];
}

export type TestAction =
  | { type: 'select'; optionId: string }
  | { type: 'clear' }
  | { type: 'saveNext' }
  | { type: 'saveMarkNext' }
  | { type: 'markNext' }
  | { type: 'goto'; index: number }
  | { type: 'next' }
  | { type: 'back' };

export function statusOf(state: QuestionState): QuestionStatus {
  if (!state.visited) return 'not_visited';
  if (state.marked) return state.saved !== null ? 'answered_marked' : 'marked';
  return state.saved !== null ? 'answered' : 'not_answered';
}

export interface StatusCounts {
  notVisited: number;
  notAnswered: number;
  answered: number;
  marked: number;
  answeredMarked: number;
}

export function countStatuses(questions: QuestionState[]): StatusCounts {
  const counts: StatusCounts = {
    notVisited: 0,
    notAnswered: 0,
    answered: 0,
    marked: 0,
    answeredMarked: 0,
  };
  for (const question of questions) {
    switch (statusOf(question)) {
      case 'not_visited':
        counts.notVisited += 1;
        break;
      case 'not_answered':
        counts.notAnswered += 1;
        break;
      case 'answered':
        counts.answered += 1;
        break;
      case 'marked':
        counts.marked += 1;
        break;
      case 'answered_marked':
        counts.answeredMarked += 1;
        break;
    }
  }
  return counts;
}

function blank(): QuestionState {
  return { visited: false, selected: null, saved: null, marked: false };
}

export function initialTestState(total: number): TestState {
  const questions = Array.from({ length: total }, blank);
  if (questions.length > 0) {
    // Arriving on question 1 counts as a visit, so it shows as "Not Answered" straight away.
    questions[0] = { ...questions[0], visited: true };
  }
  return { current: 0, questions };
}

/**
 * Moves to `index`, dropping any unsaved selection on the question being left and re-seeding the
 * arriving question's radio from its saved response.
 */
function navigate(state: TestState, index: number): TestState {
  const target = Math.min(Math.max(index, 0), state.questions.length - 1);
  const questions = state.questions.slice();

  const leaving = questions[state.current];
  questions[state.current] = { ...leaving, selected: leaving.saved };

  const arriving = questions[target];
  questions[target] = { ...arriving, visited: true, selected: arriving.saved };

  return { current: target, questions };
}

function updateCurrent(
  state: TestState,
  change: (question: QuestionState) => QuestionState,
): TestState {
  const questions = state.questions.slice();
  questions[state.current] = change(questions[state.current]);
  return { ...state, questions };
}

export function testReducer(state: TestState, action: TestAction): TestState {
  switch (action.type) {
    case 'select':
      return updateCurrent(state, (question) => ({ ...question, selected: action.optionId }));

    case 'clear':
      // "Clear Response" wipes both the on-screen selection and the saved response.
      return updateCurrent(state, (question) => ({ ...question, selected: null, saved: null }));

    case 'saveNext': {
      const saved = updateCurrent(state, (question) => ({
        ...question,
        saved: question.selected,
        marked: false,
      }));
      return navigate(saved, saved.current + 1);
    }

    case 'saveMarkNext': {
      const saved = updateCurrent(state, (question) => ({
        ...question,
        saved: question.selected,
        marked: true,
      }));
      return navigate(saved, saved.current + 1);
    }

    case 'markNext': {
      // Marks for review without saving the current selection.
      const marked = updateCurrent(state, (question) => ({ ...question, marked: true }));
      return navigate(marked, marked.current + 1);
    }

    case 'goto':
      return navigate(state, action.index);

    case 'next':
      return navigate(state, state.current + 1);

    case 'back':
      return navigate(state, state.current - 1);
  }
}

/**
 * What an action needs written to the server's answer sheet, or null if it only moves
 * around the paper.
 *
 * Derived from the state *before* the action, deliberately alongside the reducer that
 * consumes the same action: the on-screen state and the sheet must never disagree about
 * what "Save & Mark" meant, and the Android client resolves it the same way.
 */
export interface PendingSave {
  index: number;
  selected: string | null;
  marked: boolean;
}

export function pendingSaveFor(state: TestState, action: TestAction): PendingSave | null {
  const index = state.current;
  const question = state.questions[index];
  if (question === undefined) return null;

  switch (action.type) {
    case 'saveNext':
      return { index, selected: question.selected, marked: false };
    case 'saveMarkNext':
      return { index, selected: question.selected, marked: true };
    case 'markNext':
      // Marking does not save the current selection, so the saved answer is unchanged.
      return { index, selected: question.saved, marked: true };
    case 'clear':
      return { index, selected: null, marked: question.marked };
    default:
      return null;
  }
}

/** Rebuilds the on-screen state from a sitting already in progress on the server. */
export function restoreTestState(
  total: number,
  savedByIndex: Array<string | null>,
  markedByIndex: boolean[],
): TestState {
  const base = initialTestState(total);
  const questions = base.questions.map((question, index) => {
    const saved = savedByIndex[index] ?? null;
    const marked = markedByIndex[index] ?? false;
    // A question with an answer or a review flag was plainly visited, and showing it as
    // "Not Visited" on the palette after a refresh would misdescribe the paper.
    const visited = question.visited || saved !== null || marked;
    return { visited, selected: saved, saved, marked };
  });
  return { ...base, questions };
}

export function useTestState(initial: TestState) {
  const [state, dispatch] = useReducer(testReducer, initial);
  const counts = useMemo(() => countStatuses(state.questions), [state.questions]);
  const act = useCallback((action: TestAction) => dispatch(action), []);
  return { state, counts, dispatch: act };
}
