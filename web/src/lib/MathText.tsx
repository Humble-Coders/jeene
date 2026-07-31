import katex from 'katex';
import { escapeHtml, latexToPlainText } from './latexPlain';
import 'katex/dist/katex.min.css';
import { useMemo } from 'react';

type Segment = { kind: 'text' | 'math'; value: string; display?: boolean };

/**
 * Content stores math as LaTeX delimited by `$…$` (and occasionally `$$…$$`), per the backend
 * PRD's decision log. This splits a stem or option into plain-text and math runs.
 */
export function parseMath(source: string): Segment[] {
  const segments: Segment[] = [];
  let buffer = '';
  let index = 0;

  const flushText = (): void => {
    if (buffer.length > 0) {
      segments.push({ kind: 'text', value: buffer });
      buffer = '';
    }
  };

  while (index < source.length) {
    const character = source[index];

    if (character === '\\' && source[index + 1] === '$') {
      buffer += '$';
      index += 2;
      continue;
    }

    if (character === '$') {
      const display = source[index + 1] === '$';
      const delimiter = display ? '$$' : '$';
      const start = index + delimiter.length;
      const end = source.indexOf(delimiter, start);

      if (end === -1) {
        // Unbalanced delimiter — treat the rest as literal text rather than losing it.
        buffer += source.slice(index);
        break;
      }

      const body = source.slice(start, end);
      if (body.trim().length > 0) {
        flushText();
        segments.push({ kind: 'math', value: body, display });
      }
      index = end + delimiter.length;
      continue;
    }

    buffer += character;
    index += 1;
  }

  flushText();
  return segments;
}

function renderMath(value: string, display: boolean): string {
  try {
    return katex.renderToString(value, {
      displayMode: display,
      throwOnError: false,
      strict: false,
      trust: false,
      output: 'html',
    });
  } catch {
    // Never put the source on screen: "\\frac{2{\\pi}r}{v}" is not a formula a student
    // can read, it is the page looking broken. A plain-text reading at least says what
    // the maths was. Mirrors the apps' shared `latexToPlainText`.
    return `<span class="math-error">${escapeHtml(latexToPlainText(value))}</span>`;
  }
}

export function MathText({ text }: { text: string }): JSX.Element {
  const segments = useMemo(() => parseMath(text), [text]);

  return (
    <>
      {segments.map((segment, position) =>
        segment.kind === 'text' ? (
          <span key={position}>{segment.value}</span>
        ) : (
          <span
            key={position}
            className={segment.display ? 'math-display' : 'math-inline'}
            // KaTeX output for content authored by the pipeline; `trust: false` blocks \href and
            // friends, so no author-supplied URLs or raw HTML can reach the DOM.
            dangerouslySetInnerHTML={{ __html: renderMath(segment.value, segment.display ?? false) }}
          />
        ),
      )}
    </>
  );
}
