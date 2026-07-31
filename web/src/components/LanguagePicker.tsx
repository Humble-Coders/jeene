export const LANGUAGES = ['English', 'हिंदी (Hindi)'];

/**
 * The CBT screen always carries a default-language selector. Content is English-only today, so
 * the control is present and functional but the other option is not yet selectable.
 */
export function LanguagePicker({
  value,
  onChange,
  showLabel = true,
}: {
  value: string;
  onChange: (value: string) => void;
  showLabel?: boolean;
}): JSX.Element {
  return (
    <div className="language-picker">
      {showLabel ? (
        <label className="language-picker__label" htmlFor="language">
          Choose Your Default Language
        </label>
      ) : null}
      <select
        id="language"
        value={value}
        onChange={(event) => onChange(event.target.value)}
        aria-label="Choose your default language"
      >
        {LANGUAGES.map((language) => (
          <option key={language} value={language} disabled={language !== 'English'}>
            {language}
          </option>
        ))}
      </select>
    </div>
  );
}
