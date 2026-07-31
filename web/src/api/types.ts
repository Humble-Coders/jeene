/**
 * Mirrors the Pydantic response models in jeene-backend `app/schemas.py`.
 * The backend owns the paper, the clock and the marking, so these types are the contract.
 */

export interface QuestionFigure {
  image_url: string;
  /** 'stem' for figures belonging to the question body, 'explanation' for the solution's. */
  placement: string | null;
  option_id: string | null;
  caption: string | null;
}

export interface QuestionOption {
  id: string;
  text: string;
}

/** A question as it appears in a paper. Deliberately carries no answer. */
export interface PaperQuestion {
  position: number;
  section: string | null;
  question_id: string;
  question_type: string;
  question_text: string;
  options: QuestionOption[] | null;
  difficulty: string | null;
  figures: QuestionFigure[];
}

export interface TestSession {
  session_id: string;
  /** This browser's credential for this one sitting. Only returned when a code is claimed. */
  web_token: string | null;
  test_id: string;
  title: string;
  /** The student the paper belongs to; the browser has no account of its own. */
  candidate_name: string | null;
  handoff_code: string | null;
  started_at: string;
  expires_at: string;
  submitted_at: string | null;
  duration_minutes: number | null;
  marks_correct: number;
  marks_wrong: number;
  marked_for_review: string[];
  /** question_id -> chosen option ids, so a resumed sitting restores its answers. */
  responses: Record<string, string[]>;
  paper: PaperQuestion[];
}

export type ResultStatus = 'correct' | 'wrong' | 'skipped';

export interface QuestionResult {
  position: number;
  section: string | null;
  question_id: string;
  question_text: string;
  options: QuestionOption[] | null;
  figures: QuestionFigure[];
  selected_option_ids: string[];
  correct_option_ids: string[];
  explanation: string | null;
  status: ResultStatus;
}

export interface TestSessionResult {
  session_id: string;
  test_id: string;
  submitted_at: string | null;
  total_questions: number;
  correct_count: number;
  wrong_count: number;
  skipped_count: number;
  score: number;
  max_score: number;
  title: string | null;
  marks_correct: number;
  marks_wrong: number;
  review: QuestionResult[];
}
