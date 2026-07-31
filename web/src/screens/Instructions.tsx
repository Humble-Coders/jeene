import { useState } from 'react';
import { LanguagePicker } from '../components/LanguagePicker';
import { StatusShape } from '../components/StatusShape';

const LEGEND_ROWS = [
  { status: 'not_visited', text: 'You have not visited the question yet.' },
  { status: 'not_answered', text: 'You have not answered the question.' },
  { status: 'answered', text: 'You have answered the question.' },
  {
    status: 'marked',
    text: 'You have NOT answered the question, but have marked the question for review.',
  },
  {
    status: 'answered_marked',
    text: 'The question(s) "Answered and Marked for Review" will be considered for evaluation.',
  },
] as const;

function InlineArrow({ direction }: { direction: 'up' | 'down' }): JSX.Element {
  return (
    <span className="inline-arrow">
      <svg width="12" height="12" viewBox="0 0 16 16" aria-hidden="true">
        <path d={direction === 'down' ? 'M8 12L3 6h10z' : 'M8 4l5 6H3z'} fill="#fff" />
      </svg>
    </span>
  );
}

function clock(totalSeconds: number): string {
  const hours = Math.floor(totalSeconds / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = totalSeconds % 60;
  return [hours, minutes, seconds].map((part) => String(part).padStart(2, '0')).join(':');
}

export function Instructions({
  title,
  minutes,
  questionCount,
  marksCorrect,
  marksWrong,
  remainingSeconds,
  language,
  onLanguageChange,
  onBegin,
}: {
  title: string;
  minutes: number;
  questionCount: number;
  marksCorrect: number;
  marksWrong: number;
  /** The paper's clock started in the app, so it is already running while this is read. */
  remainingSeconds: number;
  language: string;
  onLanguageChange: (value: string) => void;
  onBegin: () => void;
}): JSX.Element {
  const [agreed, setAgreed] = useState(false);

  return (
    <>
      <div className="band instructions-band">
        <h1 className="instructions-band__title">GENERAL INSTRUCTIONS</h1>
        <LanguagePicker value={language} onChange={onLanguageChange} />
      </div>

      <div className="instructions">
        <h2 className="instructions__heading">Please read the instructions carefully</h2>

        <h3>General Instructions:</h3>
        <ol>
          <li>
            Total duration of {title} is {minutes} min, for {questionCount} questions.
          </li>
          <li>
            Each correct answer is worth <strong>+{marksCorrect}</strong>. Each incorrect
            answer loses <strong>{marksWrong}</strong>. Unanswered questions score nothing.
          </li>
          <li>
            <strong>Your time is already running</strong> — it started when you chose to take
            this paper on a computer. You have <strong>{clock(remainingSeconds)}</strong> left.
          </li>
          <li>
            The clock will be set at the server. The countdown timer in the top right corner of
            screen will display the remaining time available for you to complete the examination.
            When the timer reaches zero, the examination will end by itself. You will not be
            required to end or submit your examination.
          </li>
          <li>
            The Questions Palette displayed on the right side of screen will show the status of
            each question using one of the following symbols:
            <ol className="legend-list">
              {LEGEND_ROWS.map((row) => (
                <li key={row.status}>
                  <span className="legend-list__row">
                    <StatusShape status={row.status} label="" />
                    <span>{row.text}</span>
                  </span>
                </li>
              ))}
            </ol>
          </li>
          <li>
            You can click on the "&gt;" arrow which appears to the left of question palette to
            collapse the question palette thereby maximizing the question window. To view the
            question palette again, you can click on "&lt;" which appears on the right side of
            question window.
          </li>
          <li>
            You can use the language drop-down at the top right corner of your screen to change
            the language for the entire question paper.
          </li>
          <li>
            You can click on <InlineArrow direction="down" /> to navigate to the bottom and{' '}
            <InlineArrow direction="up" /> to navigate to the top of the question area, without
            scrolling.
          </li>
          <li>
            To answer a question, do the following:
            <ol type="a">
              <li>
                Click on the question number in the Question Palette at the right of your screen
                to go to that numbered question directly. Note that using this option does NOT
                save your answer to the current question.
              </li>
              <li>
                Click on <strong>Save &amp; Next</strong> to save your answer for the current
                question and then go to the next question.
              </li>
              <li>
                Click on <strong>Save &amp; Mark for Review</strong> to save your answer for the
                current question, mark it for review, and then go to the next question.
              </li>
            </ol>
          </li>
        </ol>

        <h3>Answering a Question:</h3>
        <ol start={8}>
          <li>
            Procedure for answering a multiple choice type question:
            <ol type="a">
              <li>To select your answer, click on the button of one of the options.</li>
              <li>
                To deselect your chosen answer, click on the <strong>Clear</strong> button.
              </li>
              <li>To change your chosen answer, click on the button of another option.</li>
              <li>
                To save your answer, you MUST click on the <strong>Save &amp; Next</strong>{' '}
                button.
              </li>
              <li>
                To mark the question for review, click on the{' '}
                <strong>Mark for Review &amp; Next</strong> button.
              </li>
            </ol>
          </li>
          <li>
            To change your answer to a question that has already been answered, first select that
            question for answering and then follow the procedure for answering that type of
            question.
          </li>
        </ol>

        <h3>Navigating through the paper:</h3>
        <ol start={10}>
          <li>
            This paper is a single section of {questionCount} questions. You can shuffle between
            questions at any time during the examination as per your convenience, only during the
            time stipulated.
          </li>
          <li>
            Candidate can view the paper summary as part of the legend that appears above the
            question palette.
          </li>
          <li>
            Marking scheme: <strong>+4</strong> for a correct answer, <strong>−1</strong> for an
            incorrect answer, <strong>0</strong> for an unattempted question. Your score card is
            shown immediately after you submit.
          </li>
        </ol>

        <p className="instructions__note">
          Please note all questions will appear in your default language. This language can be
          changed for a particular question later on.
        </p>

        <label className="instructions__declaration">
          <input
            type="checkbox"
            checked={agreed}
            onChange={(event) => setAgreed(event.target.checked)}
          />
          <span>
            I have read and understood the instructions. All computer hardware allotted to me are
            in proper working condition. I declare that I am not in possession of / not wearing /
            not carrying any prohibited gadget like mobile phone, bluetooth devices etc. / any
            prohibited material with me into the Examination Hall. I agree that in case of not
            adhering to the instructions, I shall be liable to be debarred from this Test and/or
            to disciplinary action, which may include ban from future Tests / Examinations.
          </span>
        </label>

        <div className="instructions__actions">
          <button
            type="button"
            className="pill-button pill-button--green"
            disabled={!agreed}
            onClick={onBegin}
          >
            I am ready to begin
          </button>
          {!agreed ? (
            <span style={{ fontSize: 14, color: '#8a8a8a' }}>
              Tick the declaration above to enable this button.
            </span>
          ) : null}
        </div>
      </div>
    </>
  );
}
