import { useEffect, useRef } from 'react';
import { MathText } from '../lib/MathText';
import { QuestionContent } from '../lib/QuestionContent';
import type { PaperQuestion, QuestionFigure } from '../api/types';

function Figures({ figures }: { figures: QuestionFigure[] }): JSX.Element | null {
  if (figures.length === 0) return null;
  return (
    <>
      {figures.map((figure) => (
        <figure className="question-pane__figure" key={figure.image_url}>
          <img src={figure.image_url} alt={figure.caption ?? 'Question figure'} />
          {figure.caption ? <figcaption>{figure.caption}</figcaption> : null}
        </figure>
      ))}
    </>
  );
}

function ArrowIcon({ direction }: { direction: 'up' | 'down' }): JSX.Element {
  return (
    <svg width="16" height="16" viewBox="0 0 16 16" aria-hidden="true">
      <path
        d={direction === 'down' ? 'M8 12.5L2.5 6h11z' : 'M8 3.5L13.5 10h-11z'}
        fill="#fff"
      />
    </svg>
  );
}

export function QuestionPane({
  question,
  index,
  selected,
  onSelect,
}: {
  question: PaperQuestion;
  index: number;
  selected: string | null;
  onSelect: (optionId: string) => void;
}): JSX.Element {
  const scroller = useRef<HTMLDivElement>(null);
  const options = question.options ?? [];

  // Each question starts at the top of its own scroll area, as on the real CBT screen.
  useEffect(() => {
    scroller.current?.scrollTo({ top: 0 });
  }, [question.question_id]);

  const scrollTo = (edge: 'top' | 'bottom'): void => {
    const node = scroller.current;
    if (!node) return;
    node.scrollTo({ top: edge === 'top' ? 0 : node.scrollHeight, behavior: 'smooth' });
  };

  // The server withholds a solution's figure while a paper is in progress; excluding
  // it here too means a change there can never quietly leak part of an answer.
  const stemFigures = question.figures.filter(
    (figure) => figure.option_id === null && figure.placement !== 'explanation',
  );

  return (
    <section className="question-pane">
      <div className="question-pane__head">
        <span className="question-pane__number">Question {index + 1}:</span>
        <div className="question-pane__meta">
          <button
            type="button"
            className="scroll-nub"
            onClick={() => scrollTo('top')}
            title="Go to the top of the question"
          >
            <ArrowIcon direction="up" />
          </button>
          <button
            type="button"
            className="scroll-nub"
            onClick={() => scrollTo('bottom')}
            title="Go to the bottom of the question"
          >
            <ArrowIcon direction="down" />
          </button>
        </div>
      </div>

      <div className="question-pane__scroller cbt-scroll" ref={scroller}>
        <div className="question-pane__stem">
          <QuestionContent text={question.question_text} />
        </div>
        <Figures figures={stemFigures} />

        <ol className="question-pane__options">
          {options.map((option, position) => (
            <li key={option.id}>
              <span className="question-pane__option-index">{position + 1}.</span>
              <span>
                <MathText text={option.text} />
                <Figures
                  figures={question.figures.filter((figure) => figure.option_id === option.id)}
                />
              </span>
            </li>
          ))}
        </ol>
      </div>

      <div className="question-pane__radios">
        {options.map((option, position) => (
          <label key={option.id}>
            <input
              type="radio"
              name={`answer-${question.question_id}`}
              checked={selected === option.id}
              onChange={() => onSelect(option.id)}
            />
            {position + 1} )
          </label>
        ))}
      </div>
    </section>
  );
}
