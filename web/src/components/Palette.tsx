import { StatusShape } from './StatusShape';
import { statusOf, type QuestionState } from '../state/testState';

export function Palette({
  questions,
  current,
  onSelect,
}: {
  questions: QuestionState[];
  current: number;
  onSelect: (index: number) => void;
}): JSX.Element {
  return (
    <div className="palette cbt-scroll">
      <div className="palette__grid">
        {questions.map((question, index) => (
          <button
            key={index}
            type="button"
            className={`palette__cell${index === current ? ' palette__cell--current' : ''}`}
            onClick={() => onSelect(index)}
            aria-label={`Question ${index + 1}, ${statusOf(question).replace(/_/g, ' ')}`}
            aria-current={index === current ? 'true' : undefined}
          >
            <StatusShape
              status={statusOf(question)}
              label={String(index + 1).padStart(2, '0')}
            />
          </button>
        ))}
      </div>
    </div>
  );
}
