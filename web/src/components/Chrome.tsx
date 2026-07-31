import type { ReactNode } from 'react';
import { JeeneLogo } from './JeeneLogo';

function HomeIcon(): JSX.Element {
  return (
    <svg width="13" height="13" viewBox="0 0 16 16" aria-hidden="true">
      <circle cx="8" cy="5" r="3" fill="#fff" />
      <path d="M2 15c0-3.3 2.7-5.5 6-5.5S14 11.7 14 15z" fill="#fff" />
    </svg>
  );
}

export function TopStrip({ onHome }: { onHome?: () => void }): JSX.Element {
  return (
    <div className="top-strip">
      <button type="button" className="top-strip__home" onClick={onHome}>
        <span className="top-strip__home-icon">
          <HomeIcon />
        </span>
        Home
      </button>
    </div>
  );
}

export function BrandHeader(): JSX.Element {
  return (
    <header className="brand-header">
      <JeeneLogo className="brand-header__mark" />
      <div className="brand-header__wordmark">
        <span className="brand-header__wordmark-en">Jeene</span>
        <span className="brand-header__tagline">YOUR SUCCESS PATH</span>
      </div>
      <div className="brand-header__divider" />
      <div className="brand-header__unit">
        <span className="brand-header__unit-primary">Computer Based Test</span>
        <span className="brand-header__unit-secondary">Jeene Educare Test Series</span>
      </div>
      <div className="brand-header__spacer" />
      <div className="brand-header__badge">
        <div className="brand-header__badge-title">Mock Test Practice</div>
        <div className="brand-header__badge-sub">NEET-UG pattern</div>
      </div>
    </header>
  );
}

export function AppFooter(): JSX.Element {
  return <footer className="app-footer">© All Rights Reserved — Jeene Educare</footer>;
}

export function AppShell({
  children,
  onHome,
  showFooter = true,
}: {
  children: ReactNode;
  onHome?: () => void;
  showFooter?: boolean;
}): JSX.Element {
  return (
    <div className="app-shell">
      <TopStrip onHome={onHome} />
      <BrandHeader />
      <main>{children}</main>
      {showFooter ? <AppFooter /> : null}
    </div>
  );
}
