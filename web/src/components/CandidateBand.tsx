import { LanguagePicker } from './LanguagePicker';

function PhotoPlaceholder(): JSX.Element {
  return (
    <svg width="58" height="58" viewBox="0 0 64 64" aria-hidden="true">
      <circle cx="32" cy="21" r="12" fill="#b6b6b6" />
      <path d="M6 62c0-13.5 11.6-22 26-22s26 8.5 26 22z" fill="#b6b6b6" />
    </svg>
  );
}

export function formatClock(totalSeconds: number): string {
  const safe = Math.max(0, Math.floor(totalSeconds));
  const hours = Math.floor(safe / 3600);
  const minutes = Math.floor((safe % 3600) / 60);
  const seconds = safe % 60;
  return [hours, minutes, seconds].map((part) => String(part).padStart(2, '0')).join(':');
}

export function CandidateBand({
  candidateName,
  examName,
  subjectName,
  remainingSeconds,
  language,
  onLanguageChange,
}: {
  candidateName: string;
  examName: string;
  subjectName: string;
  remainingSeconds: number;
  language: string;
  onLanguageChange: (value: string) => void;
}): JSX.Element {
  // Warn in the closing minutes. Strictly "less than" so a short paper doesn't start out red.
  const lowOnTime = remainingSeconds < 5 * 60;

  return (
    <div className="band candidate-band">
      <div className="candidate-band__photo">
        <PhotoPlaceholder />
      </div>

      <div className="candidate-band__fields">
        <span className="candidate-band__label">Candidate Name</span>
        <span className="candidate-band__label">:</span>
        <span className="candidate-band__value">{candidateName}</span>

        <span className="candidate-band__label">Exam Name</span>
        <span className="candidate-band__label">:</span>
        <span className="candidate-band__value">{examName}</span>

        <span className="candidate-band__label">Subject Name</span>
        <span className="candidate-band__label">:</span>
        <span className="candidate-band__value">{subjectName}</span>

        <span className="candidate-band__label">Remaining Time</span>
        <span className="candidate-band__label">:</span>
        <span>
          <span
            className={`candidate-band__clock${lowOnTime ? ' candidate-band__clock--low' : ''}`}
          >
            {formatClock(remainingSeconds)}
          </span>
        </span>
      </div>

      <div className="brand-header__spacer" />
      <LanguagePicker value={language} onChange={onLanguageChange} showLabel={false} />
    </div>
  );
}
