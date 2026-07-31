import { useState } from 'react';

const NAVY = '#1b2f5e';
const RED = '#cf3230';
const GOLD = '#e2a32c';

/** Drop the supplied artwork here and it is used automatically, as-is. */
export const LOGO_SRC = '/jeene-logo.png';

/**
 * The Jeene mark.
 *
 * Renders the real artwork from `web/public/jeene-logo.png` when that file is present. If it is
 * missing (or fails to load) it falls back to the vector stand-in below, so the header never
 * shows a broken image.
 */
export function JeeneLogo({ className }: { className?: string }): JSX.Element {
  const [useFallback, setUseFallback] = useState(false);

  if (!useFallback) {
    return (
      <img
        className={className}
        src={LOGO_SRC}
        alt="Jeene"
        onError={() => setUseFallback(true)}
      />
    );
  }

  return (
    <svg
      className={className}
      viewBox="0 0 124 118"
      role="img"
      aria-label="Jeene"
      xmlns="http://www.w3.org/2000/svg"
    >
      <g stroke="#fff" strokeWidth="2" strokeLinejoin="round">
        {/* The fan pivots near the J's hook and spreads its tips up and to the left. */}
        <path d="M22 20C8 44 14 76 44 100C36 74 30 46 30 22Z" fill={GOLD} />
        <path d="M8 42C0 64 12 88 47 105C38 82 22 62 16 44Z" fill={RED} />
        <path d="M5 70C3 86 15 100 48 109C38 97 20 84 13 70Z" fill={NAVY} />

        <path
          d="M56 44H90V78C90 94 78 104 62 104C46 104 34 95 31 81L46 76C48 84 54 89 62 89C71 89 76 83 76 74V56H56Z"
          fill={NAVY}
        />

        <path d="M80 8L120 26L80 44L40 26Z" fill={NAVY} />
      </g>

      {/* Tassel: cord anchored on the board's right corner, then bead and fringe. */}
      <path
        d="M116 27C115 34 114 40 114 45"
        stroke={RED}
        strokeWidth="2.6"
        strokeLinecap="round"
        fill="none"
      />
      <circle cx="114" cy="49" r="4" fill={NAVY} />
      <path d="M110 53H118L115.5 69H112.5Z" fill={RED} />
    </svg>
  );
}
