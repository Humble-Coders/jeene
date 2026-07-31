import { useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { AppShell } from '../components/Chrome';

export const CODE_LENGTH = 6;
const ALLOWED = /^[A-Z0-9]+$/;

export function normaliseCode(raw: string): string {
  return raw.toUpperCase().replace(/[^A-Z0-9]/g, '');
}

/** Accepts a bare code or a pasted link such as https://…/t/7K4M2Q?count=45 */
export function extractCode(raw: string): string {
  const trimmed = raw.trim();
  const fromLink = /\/t\/([A-Za-z0-9]+)/.exec(trimmed);
  return normaliseCode(fromLink ? fromLink[1] : trimmed).slice(0, CODE_LENGTH);
}

function QrIllustration(): JSX.Element {
  // A stylised stand-in for the QR the Jeene app shows next to the code. It is decorative:
  // the code below it is what the candidate actually types in.
  const modules = [
    '1110111', '1000101', '1011101', '0100010', '1101011', '1010100', '0111011',
  ];
  return (
    <svg className="code-help__qr" viewBox="0 0 33 33" role="img" aria-label="QR code illustration">
      <rect width="33" height="33" fill="#fff" />
      {[
        [1, 1],
        [23, 1],
        [1, 23],
      ].map(([x, y]) => (
        <g key={`${x}-${y}`}>
          <rect x={x} y={y} width="9" height="9" fill="none" stroke="#2b2b2b" strokeWidth="1.6" />
          <rect x={x + 3} y={y + 3} width="3" height="3" fill="#2b2b2b" />
        </g>
      ))}
      {modules.map((row, rowIndex) =>
        row.split('').map((cell, columnIndex) =>
          cell === '1' ? (
            <rect
              key={`${rowIndex}-${columnIndex}`}
              x={13 + columnIndex * 2.4}
              y={13 + rowIndex * 2.4}
              width="2"
              height="2"
              fill="#2b2b2b"
            />
          ) : null,
        ),
      )}
    </svg>
  );
}

export function CodeEntry(): JSX.Element {
  const navigate = useNavigate();
  const [digits, setDigits] = useState<string[]>(Array(CODE_LENGTH).fill(''));
  const [error, setError] = useState('');
  const inputs = useRef<Array<HTMLInputElement | null>>([]);

  const focus = (index: number): void => {
    inputs.current[Math.min(Math.max(index, 0), CODE_LENGTH - 1)]?.focus();
  };

  const writeCode = (code: string, focusIndex?: number): void => {
    const next = Array(CODE_LENGTH).fill('');
    for (let i = 0; i < Math.min(code.length, CODE_LENGTH); i++) next[i] = code[i];
    setDigits(next);
    setError('');
    focus(focusIndex ?? Math.min(code.length, CODE_LENGTH - 1));
  };

  const handleChange = (index: number, raw: string): void => {
    const cleaned = normaliseCode(raw);
    if (cleaned.length > 1) {
      writeCode(digits.slice(0, index).join('') + cleaned);
      return;
    }
    const next = digits.slice();
    next[index] = cleaned;
    setDigits(next);
    setError('');
    if (cleaned) focus(index + 1);
  };

  const handleKeyDown = (index: number, event: React.KeyboardEvent<HTMLInputElement>): void => {
    if (event.key === 'Backspace' && digits[index] === '' && index > 0) {
      event.preventDefault();
      const next = digits.slice();
      next[index - 1] = '';
      setDigits(next);
      focus(index - 1);
      return;
    }
    if (event.key === 'ArrowLeft') {
      event.preventDefault();
      focus(index - 1);
    }
    if (event.key === 'ArrowRight') {
      event.preventDefault();
      focus(index + 1);
    }
  };

  const submit = (event: React.FormEvent): void => {
    event.preventDefault();
    const code = digits.join('');
    if (code.length !== CODE_LENGTH || !ALLOWED.test(code)) {
      setError(`Enter the full ${CODE_LENGTH}-character code from your Jeene app.`);
      return;
    }
    navigate(`/t/${code}`);
  };

  return (
    <AppShell>
      <div className="code-page">
        <form className="code-card" onSubmit={submit}>
          <h1 className="code-card__title">Start your test on this browser</h1>
          <p className="code-card__subtitle">
            Open <strong>Take Test → On browser</strong> in the Jeene app and enter the
            {' '}
            {CODE_LENGTH}-character code it shows. The code decides your question paper, so the
            same code always opens the same test.
          </p>

          <div className="code-inputs">
            {digits.map((digit, index) => (
              <input
                key={index}
                ref={(node) => {
                  inputs.current[index] = node;
                }}
                value={digit}
                onChange={(event) => handleChange(index, event.target.value)}
                onKeyDown={(event) => handleKeyDown(index, event)}
                onPaste={(event) => {
                  event.preventDefault();
                  writeCode(extractCode(event.clipboardData.getData('text')));
                }}
                inputMode="text"
                autoComplete="off"
                autoCapitalize="characters"
                spellCheck={false}
                maxLength={1}
                aria-label={`Test code character ${index + 1}`}
                autoFocus={index === 0}
              />
            ))}
          </div>
          <p className="code-error">{error}</p>

          <div className="code-card__actions">
            <button type="submit" className="pill-button pill-button--green">
              Start Test
            </button>
            <span style={{ fontSize: 14, color: '#8a8a8a' }}>
              You can also paste the full link from the app.
            </span>
          </div>

          <div className="code-help">
            <div className="code-help__phone">
              <div className="code-help__phone-title">On your phone</div>
              <QrIllustration />
              <div className="code-help__phone-code">7K4M2Q</div>
              <div className="code-help__phone-hint">Scan or type this code</div>
            </div>
            <div className="code-help__steps">
              <strong>How this works</strong>
              <ol>
                <li>In the Jeene app, tap <strong>Take Test</strong>.</li>
                <li>
                  Choose <strong>On browser</strong> — the app shows a QR code and a
                  {' '}
                  {CODE_LENGTH}-character code.
                </li>
                <li>Scan the QR, or type the code here, to open the paper on this screen.</li>
                <li>
                  Your questions come from the Jeene question bank, so this is real CBT practice.
                </li>
              </ol>
            </div>
          </div>
        </form>
      </div>
    </AppShell>
  );
}
