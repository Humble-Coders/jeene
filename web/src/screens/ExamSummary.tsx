import type { StatusCounts } from '../state/testState';

export function ExamSummary({
  total,
  counts,
  onConfirm,
  onCancel,
}: {
  total: number;
  counts: StatusCounts;
  onConfirm: () => void;
  onCancel: () => void;
}): JSX.Element {
  return (
    <div className="sheet">
      <h1 className="sheet__title">Exam Summary</h1>

      <table className="summary-table">
        <thead>
          <tr>
            <th>No of Questions</th>
            <th>Answered</th>
            <th>Not Answered</th>
            <th>Marked for Review</th>
            <th>
              Answered &amp; Marked for Review (will be considered for evaluation)
            </th>
            <th>Not Visited</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td>{total}</td>
            <td>{counts.answered}</td>
            <td>{counts.notAnswered}</td>
            <td>{counts.marked}</td>
            <td>{counts.answeredMarked}</td>
            <td>{counts.notVisited}</td>
          </tr>
        </tbody>
      </table>

      <div className="summary-confirm">
        <p className="summary-confirm__question">
          Are you sure you want to submit for final marking?
          <br />
          No changes will be allowed after submission.
        </p>
        <div className="summary-confirm__buttons">
          <button type="button" className="plain-button" onClick={onConfirm}>
            Yes
          </button>
          <button type="button" className="plain-button" onClick={onCancel}>
            No
          </button>
        </div>
      </div>
    </div>
  );
}
