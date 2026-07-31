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
            Start a test in the Jeene app, choose <strong>On a computer</strong>, and enter the
            {' '}
            {CODE_LENGTH}-character code it shows you. Your paper opens here with the clock
            already running, and your answers are saved to your Jeene account as you go.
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
              You can paste the code straight in.
            </span>
          </div>

          <div className="code-help">
            <div className="code-help__phone">
              <div className="code-help__phone-title">On your phone</div>
              <div className="code-help__phone-code">7K4M2Q</div>
              <div className="code-help__phone-hint">The code the app shows you</div>
            </div>
            <div className="code-help__steps">
              <strong>How this works</strong>
              <ol>
                <li>In the Jeene app, open the test you want to take.</li>
                <li>
                  Choose <strong>On a computer</strong> — the app shows a
                  {' '}
                  {CODE_LENGTH}-character code.
                </li>
                <li>Type that code here to open the same paper on this screen.</li>
                <li>
                  You can switch back to your phone at any time; the paper and your answers
                  follow you.
                </li>
              </ol>
            </div>
          </div>
        </form>
      </div>
    </AppShell>
  );
}
