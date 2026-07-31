/**
 * Mirrors the Pydantic response models in jeene-backend `app/schemas.py`.
 * The backend is read-only for this project, so these types are the contract.
 */

export interface Chapter {
  node_id: string;
  title: string;
  chapter_number: number | null;
  /** Subject id, e.g. 'phy'. */
  subject: string | null;
  /** Human-readable subject title, e.g. 'Physics'. */
  subject_name: string | null;
  class_level: number | null;
}

export interface QuestionFigure {
  image_url: string;
  /** 'stem' for figures belonging to the question body, otherwise tied to an option. */
  placement: string | null;
  option_id: string | null;
  caption: string | null;
}

export interface QuestionOption {
  id: string;
  text: string;
}

export interface Question {
  question_id: string;
  question_type: string;
  question_text: string;
  options: QuestionOption[] | null;
  difficulty: string | null;
  figures: QuestionFigure[];
  /**
   * Tree node ids this question is tagged to. Lets a paper be narrowed to specific concepts
   * without a round trip per concept. Not an answer leak — the same ids appear in the chapter tree.
   */
  concept_ids: string[];
}

export interface PaginatedQuestions {
  items: Question[];
  total: number;
  limit: number;
  offset: number;
}

export interface ConceptTag {
  concept_node_id: string;
  is_primary: boolean;
}

export interface QuestionAnswer {
  question_id: string;
  correct_option_ids: string[];
  explanation: { text?: string; format?: string } | null;
  concepts: ConceptTag[];
}
