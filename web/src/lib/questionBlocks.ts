/**
 * Splits stored question text into prose and tables.
 *
 * Mirrors the shared Kotlin `util/QuestionBlocks.kt` the two apps use. Matching
 * questions ("Column-I / Column-II") arrive as the Word table they came from, and the
 * pairing between the columns *is* the question — rendered as text it reads as a wall
 * of pipes. The three clients draw a table with completely different primitives, but
 * they must agree on which cells line up, or the same question would pair different
 * entries on different devices.
 */

export interface QuestionTable {
  /** The first row, when it reads as a header. Empty when the table has none. */
  header: string[];
  rows: string[][];
  columnCount: number;
  /**
   * How many grid columns each header cell covers. A "Column-I | Column-II" header sits
   * above four body cells — label and value for each side — because that is how the
   * table is drawn on paper.
   */
  headerSpan: number;
}

export type QuestionBlock =
  | { kind: 'prose'; text: string }
  | { kind: 'table'; table: QuestionTable };

const OPEN = '[TABLE]';
const CLOSE = '[/TABLE]';

function pushProse(out: QuestionBlock[], raw: string): void {
  const trimmed = raw.replace(/^[\s\n]+|[\s\n]+$/g, '');
  if (trimmed.length > 0) out.push({ kind: 'prose', text: trimmed });
}

/** Pipe-delimited rows, one per line, as `docx_extract.py` writes them. */
function parseTable(body: string): QuestionTable | null {
  const rows = body
    .split('\n')
    .map((line) => line.trim())
    .filter((line) => line.startsWith('|'))
    .map((line) =>
      line
        .replace(/^\|+/, '')
        .replace(/\|+$/, '')
        .split('|')
        .map((cell) => cell.trim()),
    )
    .filter((cells) => cells.some((cell) => cell.length > 0));

  if (rows.length === 0) return null;

  // Word puts the column titles in the first row, and every matching question in the
  // pipeline is drawn that way — "Column-I | Column-II" or "List-I | List-II" — whether
  // or not those titles span the body's cells. A single row is data, because a table of
  // nothing but headings says nothing.
  const hasHeader = rows.length > 1;
  const header = hasHeader ? rows[0] : [];
  const body_ = hasHeader ? rows.slice(1) : rows;

  const columnCount = Math.max(header.length, ...body_.map((row) => row.length));
  const headerSpan =
    header.length === 0 || columnCount % header.length !== 0
      ? 1
      : columnCount / header.length;

  return { header, rows: body_, columnCount, headerSpan };
}

/**
 * Text with no table comes back as a single prose block, so callers can always render
 * the result the same way. An unclosed `[TABLE]` is treated as prose rather than
 * swallowing the rest of the question.
 */
export function parseQuestionBlocks(text: string): QuestionBlock[] {
  if (!text.includes(OPEN)) return [{ kind: 'prose', text }];

  const out: QuestionBlock[] = [];
  let index = 0;
  while (index < text.length) {
    const open = text.indexOf(OPEN, index);
    if (open < 0) {
      pushProse(out, text.slice(index));
      break;
    }
    const close = text.indexOf(CLOSE, open + OPEN.length);
    if (close < 0) {
      // No closing marker: the rest is prose, the marker included.
      pushProse(out, text.slice(index));
      break;
    }
    pushProse(out, text.slice(index, open));
    const table = parseTable(text.slice(open + OPEN.length, close));
    if (table) out.push({ kind: 'table', table });
    index = close + CLOSE.length;
  }
  return out.length > 0 ? out : [{ kind: 'prose', text }];
}

/** The cell at `index`, padding short rows rather than truncating the grid. */
export function cellAt(row: string[], index: number): string {
  return row[index] ?? '';
}
