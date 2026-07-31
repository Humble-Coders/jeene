/**
 * A last-resort reading of a formula as plain text.
 *
 * Used when KaTeX cannot render a span. Showing the raw source is never acceptable —
 * a student cannot read `\frac{2{\pi}r}{v}` — so commands are dropped, the common
 * symbols become their Unicode glyphs, and the grouping braces go.
 *
 * Mirrors the apps' shared `util/LatexNormalizer.kt`.
 */
const SYMBOLS: Record<string, string> = {
  times: '×', div: '÷', pm: '±', mp: '∓', cdot: '·',
  approx: '≈', neq: '≠', leq: '≤', geq: '≥', ne: '≠', le: '≤', ge: '≥',
  sim: '∼', propto: '∝', infty: '∞',
  rightarrow: '→', leftarrow: '←', Rightarrow: '⇒', Leftarrow: '⇐',
  leftrightarrow: '↔', Leftrightarrow: '⇔', rightleftharpoons: '⇌',
  xrightarrow: '→', therefore: '∴', because: '∵',
  alpha: 'α', beta: 'β', gamma: 'γ', delta: 'δ', epsilon: 'ε', theta: 'θ',
  lambda: 'λ', mu: 'μ', nu: 'ν', pi: 'π', rho: 'ρ', sigma: 'σ', tau: 'τ',
  phi: 'φ', omega: 'ω', Delta: 'Δ', Omega: 'Ω', Sigma: 'Σ', Phi: 'Φ', Lambda: 'Λ',
  circ: '°', degree: '°', prime: '′', sqrt: '√',
  int: '∫', sum: '∑', partial: '∂', nabla: '∇',
  left: '', right: '', displaystyle: '', limits: '',
  frac: '', dfrac: '', tfrac: '', text: '', mathrm: '',
};

const isCommandChar = (c: string): boolean => /[a-zA-Z]/.test(c);

export function latexToPlainText(math: string): string {
  let out = '';
  let i = 0;
  while (i < math.length) {
    const c = math[i];
    if (c === '\\' && i + 1 < math.length && isCommandChar(math[i + 1])) {
      let j = i + 1;
      while (j < math.length && isCommandChar(math[j])) j += 1;
      const name = math.slice(i + 1, j);
      out += name in SYMBOLS ? SYMBOLS[name] : ' ';
      i = j;
    } else if (c === '\\' && i + 1 < math.length) {
      // A backslash escaping punctuation: keep what it escapes.
      out += math[i + 1];
      i += 2;
    } else if (c === '{' || c === '}') {
      i += 1;
    } else {
      out += c;
      i += 1;
    }
  }
  return out.replace(/\s+/g, ' ').trim();
}

export function escapeHtml(value: string): string {
  return value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}
