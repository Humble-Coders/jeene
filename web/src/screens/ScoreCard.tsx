import { useMemo, useState } from 'react';
import { QuestionContent } from '../lib/QuestionContent';
import type { GradedRow, Result } from '../state/grading';

type SortKey = 'number' | 'selected' | 'status' | 'correct';
type SortDirection = 'asc' | 'desc';

const PAGE_SIZES = [10, 25, 50, 100];

function compare(a: GradedRow, b: GradedRow, key: SortKey): number {
  switch (key) {
    case 'number':
      return a.number - b.number;
    case 'selected':
      return (a.selectedNumber ?? 99) - (b.selectedNumber ?? 99);
    case 'correct':
      return (a.correctNumber ?? 99) - (b.correctNumber ?? 99);
    case 'status':
      return a.status.localeCompare(b.status);
  }
}

function SortableHeader({
  label,
  active,
  direction,
  onClick,
}: {
  label: string;
  active: boolean;
  direction: SortDirection;
  onClick: () => void;
}): JSX.Element {
  return (
    <th aria-sort={active ? (direction === 'asc' ? 'ascending' : 'descending') : 'none'}>
      <button type="button" onClick={onClick}>
        {label}
        <span aria-hidden="true">{active ? (direction === 'asc' ? '↑' : '↓') : '⇅'}</span>
      </button>
    </th>
  );
}

export function ScoreCard({
  result,
  onBack,
}: {
  result: Result;
  onBack: () => void;
}): JSX.Element {
  const [pageSize, setPageSize] = useState<number>(10);
  const [search, setSearch] = useState('');
  const [sortKey, setSortKey] = useState<SortKey>('number');
  const [direction, setDirection] = useState<SortDirection>('asc');
  const [showDetail, setShowDetail] = useState(false);
  const [page, setPage] = useState(0);

  const filtered = useMemo(() => {
    const needle = search.trim().toLowerCase();
    const matched =
      needle === ''
        ? result.rows
        : result.rows.filter((row) =>
            [
              `question ${row.number}`,
              row.status,
              row.selectedNumber === null ? '---' : String(row.selectedNumber),
              String(row.correctNumber ?? ''),
              row.question.question_text,
              row.chapterTitle ?? '',
            ]
              .join(' ')
              .toLowerCase()
              .includes(needle),
          );

    const sorted = matched.slice().sort((a, b) => compare(a, b, sortKey));
    return direction === 'asc' ? sorted : sorted.reverse();
  }, [result.rows, search, sortKey, direction]);

  const pageCount = Math.max(1, Math.ceil(filtered.length / pageSize));
  const safePage = Math.min(page, pageCount - 1);
  const visible = filtered.slice(safePage * pageSize, safePage * pageSize + pageSize);

  const sortBy = (key: SortKey): void => {
    if (key === sortKey) {
      setDirection(direction === 'asc' ? 'desc' : 'asc');
    } else {
      setSortKey(key);
      setDirection('asc');
    }
    setPage(0);
  };

  return (
    <div className="sheet">
      <div className="score-head">
        <div className="score-head__prompt">
          Please provide your valuable feedback about Mock Test:
        </div>
        <div className="score-head__actions">
          <button type="button" className="score-head__feedback">
            Student Feedback
          </button>
          <button type="button" className="score-head__back" onClick={onBack}>
            Back
          </button>
        </div>
      </div>

      <table className="score-card">
        <caption>Score Card</caption>
        <tbody>
          <tr>
            <td>Total Question</td>
            <td className="score-card__value">{result.totalQuestions}</td>
            <td>Total Attempted</td>
            <td className="score-card__value">{result.attempted}</td>
          </tr>
          <tr>
            <td>Correct Answers</td>
            <td className="score-card__value">{result.correct}</td>
            <td>Incorrect Answers</td>
            <td className="score-card__value">{result.incorrect}</td>
          </tr>
          <tr>
            <td>Score</td>
            <td className="score-card__value">{result.score}</td>
            <td colSpan={2} />
          </tr>
        </tbody>
      </table>

      <div className="review-controls">
        <label>
          Show{' '}
          <select
            value={pageSize}
            onChange={(event) => {
              setPageSize(Number(event.target.value));
              setPage(0);
            }}
          >
            {PAGE_SIZES.filter((size) => size < result.totalQuestions).map((size) => (
              <option key={size} value={size}>
                {size}
              </option>
            ))}
            <option value={result.totalQuestions}>All ({result.totalQuestions})</option>
          </select>{' '}
          entries
        </label>

        <label className="review-controls__toggle">
          <input
            type="checkbox"
            checked={showDetail}
            onChange={(event) => setShowDetail(event.target.checked)}
          />
          Show question &amp; solution
        </label>

        <label>
          Search:{' '}
          <input
            value={search}
            onChange={(event) => {
              setSearch(event.target.value);
              setPage(0);
            }}
          />
        </label>
      </div>

      <table className="review-table">
        <thead>
          <tr>
            <SortableHeader
              label="Question No."
              active={sortKey === 'number'}
              direction={direction}
              onClick={() => sortBy('number')}
            />
            <SortableHeader
              label="selected Option"
              active={sortKey === 'selected'}
              direction={direction}
              onClick={() => sortBy('selected')}
            />
            <SortableHeader
              label="Status"
              active={sortKey === 'status'}
              direction={direction}
              onClick={() => sortBy('status')}
            />
            <SortableHeader
              label="Correct Option"
              active={sortKey === 'correct'}
              direction={direction}
              onClick={() => sortBy('correct')}
            />
          </tr>
        </thead>
        <tbody>
          {visible.map((row) => (
            <tr key={row.question.question_id}>
              <td>
                Question {row.number}:
                {showDetail ? (
                  <>
                    <div className="review-table__stem">
                      <QuestionContent text={row.question.question_text} />
                    </div>
                    {row.explanation ? (
                      <div className="review-table__solution">
                        <QuestionContent text={row.explanation} />
                      </div>
                    ) : null}
                  </>
                ) : null}
              </td>
              <td>
                {row.selectedNumber === null ? (
                  <span className="review-table__na">---</span>
                ) : (
                  row.selectedNumber
                )}
              </td>
              <td>
                {row.status === 'N/A' ? (
                  <span className="review-table__na">N/A</span>
                ) : (
                  <span
                    className={`status-chip status-chip--${
                      row.status === 'CORRECT' ? 'correct' : 'wrong'
                    }`}
                  >
                    {row.status}
                  </span>
                )}
              </td>
              <td>{row.correctNumber ?? <span className="review-table__na">—</span>}</td>
            </tr>
          ))}
          {visible.length === 0 ? (
            <tr>
              <td colSpan={4} className="review-table__na">
                No matching questions.
              </td>
            </tr>
          ) : null}
        </tbody>
      </table>

      <div className="review-controls">
        <span>
          Showing {filtered.length === 0 ? 0 : safePage * pageSize + 1} to{' '}
          {Math.min(filtered.length, (safePage + 1) * pageSize)} of {filtered.length} entries
        </span>
        <span style={{ display: 'inline-flex', gap: 10 }}>
          <button
            type="button"
            className="plain-button"
            disabled={safePage === 0}
            onClick={() => setPage(safePage - 1)}
          >
            Previous
          </button>
          <button
            type="button"
            className="plain-button"
            disabled={safePage >= pageCount - 1}
            onClick={() => setPage(safePage + 1)}
          >
            Next
          </button>
        </span>
      </div>
    </div>
  );
}
