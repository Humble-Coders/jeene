import { StatusShape } from './StatusShape';
import type { StatusCounts } from '../state/testState';

export function Legend({ counts }: { counts: StatusCounts }): JSX.Element {
  return (
    <div className="legend-box">
      <div className="legend-box__item">
        <StatusShape status="not_visited" label={counts.notVisited} />
        <span>Not Visited</span>
      </div>
      <div className="legend-box__item">
        <StatusShape status="not_answered" label={counts.notAnswered} />
        <span>Not Answered</span>
      </div>
      <div className="legend-box__item">
        <StatusShape status="answered" label={counts.answered} />
        <span>Answered</span>
      </div>
      <div className="legend-box__item">
        <StatusShape status="marked" label={counts.marked} />
        <span>Marked for Review</span>
      </div>
      <div className="legend-box__item legend-box__item--wide">
        <StatusShape status="answered_marked" label={counts.answeredMarked} />
        <span>
          Answered &amp; Marked for Review
          <span className="legend-box__caption-sub">(will be considered for evaluation)</span>
        </span>
      </div>
    </div>
  );
}
