import type { QuestionStatus } from '../state/testState';

const CLASS_BY_STATUS: Record<QuestionStatus, string> = {
  not_visited: 'shape shape--not-visited',
  not_answered: 'shape shape--pennant shape--not-answered',
  answered: 'shape shape--pennant shape--answered',
  marked: 'shape shape--circle',
  answered_marked: 'shape shape--circle shape--answered-marked',
};

function TickBadge(): JSX.Element {
  return (
    <svg className="shape__badge" viewBox="0 0 14 14" aria-hidden="true">
      <rect width="14" height="14" rx="2" fill="#3fae43" />
      <path
        d="M3.2 7.4l2.4 2.4 5-5"
        fill="none"
        stroke="#fff"
        strokeWidth="1.9"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  );
}

/**
 * The five palette markers: grey square, orange pennant, green pennant, purple circle, and a
 * purple circle carrying a green tick badge.
 */
export function StatusShape({
  status,
  label,
}: {
  status: QuestionStatus;
  label: string | number;
}): JSX.Element {
  return (
    <span className={CLASS_BY_STATUS[status]}>
      {label}
      {status === 'answered_marked' ? <TickBadge /> : null}
    </span>
  );
}
