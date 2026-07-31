import { useCallback, useEffect, useRef, useState } from 'react';
import { useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { AppFooter, BrandHeader, TopStrip } from '../components/Chrome';
import { CandidateBand } from '../components/CandidateBand';
import { Legend } from '../components/Legend';
import { Palette } from '../components/Palette';
import { QuestionPane } from '../components/QuestionPane';
import { Instructions } from './Instructions';
import { ExamSummary } from './ExamSummary';
import { ScoreCard } from './ScoreCard';
import { buildPaper, parsePaperConfig, type Paper } from '../api/paper';
import { gradePaper, type Result } from '../state/grading';
import { useTestState } from '../state/testState';
import { CODE_LENGTH } from './CodeEntry';

type Phase = 'instructions' | 'test' | 'summary' | 'grading' | 'score';

function StatusPage({
  title,
  detail,
  spinner = false,
  progress,
  children,
}: {
  title: string;
  detail?: string;
  spinner?: boolean;
  progress?: number;
  children?: React.ReactNode;
}): JSX.Element {
  return (
    <div className="status-page">
      {spinner ? <div className="spinner" /> : null}
      <h1 className="status-page__title">{title}</h1>
      {detail ? <p className="status-page__detail">{detail}</p> : null}
      {progress !== undefined ? (
        <div className="progress-bar">
          <div className="progress-bar__fill" style={{ width: `${progress * 100}%` }} />
        </div>
      ) : null}
      {children}
    </div>
  );
}

/** Loads the paper for a code, then hands off to the session below. */
export function TestRoute(): JSX.Element {
  const { code = '' } = useParams();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  // Read once, on mount. The paper must stay fixed for the life of the attempt, so a later URL
  // edit is deliberately ignored rather than rebuilding the paper under the candidate.
  const [config] = useState(() => parsePaperConfig(code, searchParams));

  const [paper, setPaper] = useState<Paper | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState('Connecting to the Jeene question bank…');

  const validCode = /^[A-Z0-9]+$/.test(config.code) && config.code.length === CODE_LENGTH;

  useEffect(() => {
    if (!validCode) return;
    let cancelled = false;

    buildPaper(config, (text) => {
      if (!cancelled) setMessage(text);
    })
      .then((built) => {
        if (!cancelled) setPaper(built);
      })
      .catch((cause: unknown) => {
        if (!cancelled) {
          setError(cause instanceof Error ? cause.message : 'Could not load this test.');
        }
      });

    return () => {
      cancelled = true;
    };
  }, [config, validCode]);

  if (!validCode) {
    return (
      <div className="app-shell">
        <TopStrip onHome={() => navigate('/')} />
        <BrandHeader />
        <main>
          <StatusPage
            title="That test code doesn't look right"
            detail={`A Jeene test code is ${CODE_LENGTH} letters and numbers. Go back and enter the code shown in your app.`}
          >
            <div style={{ marginTop: 22 }}>
              <button
                type="button"
                className="pill-button pill-button--blue"
                onClick={() => navigate('/')}
              >
                Enter code again
              </button>
            </div>
          </StatusPage>
        </main>
        <AppFooter />
      </div>
    );
  }

  if (error !== null) {
    return (
      <div className="app-shell">
        <TopStrip onHome={() => navigate('/')} />
        <BrandHeader />
        <main>
          <StatusPage title="This test could not be loaded" detail={error}>
            <div style={{ marginTop: 22, display: 'flex', gap: 12, justifyContent: 'center' }}>
              <button
                type="button"
                className="pill-button pill-button--green"
                onClick={() => window.location.reload()}
              >
                Try again
              </button>
              <button
                type="button"
                className="pill-button pill-button--ghost"
                onClick={() => navigate('/')}
              >
                Enter a different code
              </button>
            </div>
          </StatusPage>
        </main>
        <AppFooter />
      </div>
    );
  }

  if (paper === null) {
    return (
      <div className="app-shell">
        <TopStrip onHome={() => navigate('/')} />
        <BrandHeader />
        <main>
          <StatusPage title="Preparing your test" detail={message} spinner />
        </main>
        <AppFooter />
      </div>
    );
  }

  return <TestSession paper={paper} key={paper.config.code} />;
}

function ChevronIcon({ direction }: { direction: 'left' | 'right' }): JSX.Element {
  return (
    <svg width="14" height="14" viewBox="0 0 16 16" aria-hidden="true">
      <path
        d={direction === 'right' ? 'M5 2l6 6-6 6z' : 'M11 2L5 8l6 6z'}
        fill="#fff"
      />
    </svg>
  );
}

function TestSession({ paper }: { paper: Paper }): JSX.Element {
  const navigate = useNavigate();
  const { config, questions } = paper;

  const totalSeconds = config.minutes * 60;
  const [phase, setPhase] = useState<Phase>('instructions');
  const [language, setLanguage] = useState('English');
  const [paletteOpen, setPaletteOpen] = useState(true);
  const [startedAt, setStartedAt] = useState<number | null>(null);
  const [remaining, setRemaining] = useState(totalSeconds);
  const [result, setResult] = useState<Result | null>(null);
  const [gradedCount, setGradedCount] = useState(0);

  const { state, counts, dispatch } = useTestState(questions.length);
  const gradingStarted = useRef(false);

  const chapterTitleOf = useCallback(
    (questionId: string): string | null => {
      const chapterId = paper.chapterOfQuestion[questionId];
      return chapterId ? paper.chapterTitles[chapterId] ?? null : null;
    },
    [paper],
  );

  const runGrading = useCallback((): void => {
    if (gradingStarted.current) return;
    gradingStarted.current = true;
    setPhase('grading');
    gradePaper(questions, state.questions, chapterTitleOf, (done) => setGradedCount(done))
      .then((graded) => {
        setResult(graded);
        setPhase('score');
      })
      .catch(() => {
        // gradePaper already tolerates individual failures; this is the last resort.
        gradingStarted.current = false;
        setPhase('summary');
      });
  }, [questions, state.questions, chapterTitleOf]);

  // The clock runs from the moment the candidate begins and keeps running behind the summary. It
  // is derived from elapsed wall-clock time rather than counted ticks, so a backgrounded tab
  // (where browsers throttle timers) can never hand back extra minutes on a 3-hour paper.
  useEffect(() => {
    if (startedAt === null || (phase !== 'test' && phase !== 'summary')) return;

    const update = (): void => {
      const elapsed = Math.floor((Date.now() - startedAt) / 1000);
      setRemaining(Math.max(0, totalSeconds - elapsed));
    };

    update();
    const timer = window.setInterval(update, 250);
    return () => window.clearInterval(timer);
  }, [phase, startedAt, totalSeconds]);

  useEffect(() => {
    if (remaining === 0 && (phase === 'test' || phase === 'summary')) runGrading();
  }, [remaining, phase, runGrading]);

  // Leaving mid-test loses the attempt, so make the browser ask first.
  useEffect(() => {
    if (phase !== 'test' && phase !== 'summary') return;
    const warn = (event: BeforeUnloadEvent): void => {
      event.preventDefault();
      event.returnValue = '';
    };
    window.addEventListener('beforeunload', warn);
    return () => window.removeEventListener('beforeunload', warn);
  }, [phase]);

  useEffect(() => {
    document.title =
      phase === 'score'
        ? `Score card — ${config.examName}`
        : `${config.examName} — ${config.code}`;
  }, [phase, config.examName, config.code]);

  const goHome = (): void => {
    if (phase === 'test' || phase === 'summary') {
      const leave = window.confirm(
        'Leaving now will end this test without submitting it. Continue?',
      );
      if (!leave) return;
    }
    navigate('/');
  };

  const header = (
    <>
      <TopStrip onHome={goHome} />
      <BrandHeader />
    </>
  );

  if (phase === 'instructions') {
    return (
      <div className="app-shell">
        {header}
        <main>
          <Instructions
            config={config}
            subjectName={paper.subjectName}
            questionCount={questions.length}
            language={language}
            onLanguageChange={setLanguage}
            onBegin={() => {
              setStartedAt(Date.now());
              setPhase('test');
            }}
          />
        </main>
        <AppFooter />
      </div>
    );
  }

  const band = (
    <CandidateBand
      candidateName={config.candidateName}
      examName={config.examName}
      subjectName={paper.subjectName}
      remainingSeconds={remaining}
      language={language}
      onLanguageChange={setLanguage}
    />
  );

  if (phase === 'grading') {
    return (
      <div className="app-shell">
        {header}
        <main>
          <StatusPage
            title="Submitting your paper"
            detail={`Evaluating ${gradedCount} of ${questions.length} questions against the answer key…`}
            spinner
            progress={questions.length === 0 ? 1 : gradedCount / questions.length}
          />
        </main>
        <AppFooter />
      </div>
    );
  }

  if (phase === 'score' && result !== null) {
    return (
      <div className="app-shell">
        {header}
        {band}
        <main>
          <ScoreCard result={result} onBack={() => navigate('/')} />
        </main>
        <AppFooter />
      </div>
    );
  }

  if (phase === 'summary') {
    return (
      <div className="app-shell">
        {header}
        {band}
        <main>
          <ExamSummary
            total={questions.length}
            counts={counts}
            onConfirm={runGrading}
            onCancel={() => setPhase('test')}
          />
        </main>
        <AppFooter />
      </div>
    );
  }

  const current = state.current;
  const question = questions[current];
  const questionState = state.questions[current];
  const isLast = current === questions.length - 1;

  return (
    <div className="app-shell">
      {header}
      {band}
      <main>
        <div className="test-body">
          <div className="test-body__question">
            <QuestionPane
              question={question}
              index={current}
              selected={questionState.selected}
              onSelect={(optionId) => dispatch({ type: 'select', optionId })}
            />

            <div className="answer-actions">
              <button
                type="button"
                className="pill-button pill-button--green"
                onClick={() => dispatch({ type: 'saveNext' })}
              >
                Save &amp; Next
              </button>
              <button
                type="button"
                className="pill-button pill-button--ghost"
                onClick={() => dispatch({ type: 'clear' })}
              >
                Clear
              </button>
              <button
                type="button"
                className="pill-button pill-button--amber"
                onClick={() => dispatch({ type: 'saveMarkNext' })}
              >
                Save &amp; Mark for Review
              </button>
              <button
                type="button"
                className="pill-button pill-button--blue"
                onClick={() => dispatch({ type: 'markNext' })}
              >
                Mark for Review &amp; Next
              </button>
            </div>

            <div className="nav-actions">
              <button
                type="button"
                className="pill-button pill-button--ghost"
                disabled={current === 0}
                onClick={() => dispatch({ type: 'back' })}
              >
                &lt;&lt; Back
              </button>
              <button
                type="button"
                className="pill-button pill-button--ghost"
                disabled={isLast}
                onClick={() => dispatch({ type: 'next' })}
              >
                Next &gt;&gt;
              </button>
              <div className="nav-actions__spacer" />
              <button
                type="button"
                className="pill-button pill-button--green"
                onClick={() => setPhase('summary')}
              >
                Submit
              </button>
            </div>
          </div>

          <button
            type="button"
            className="test-body__handle"
            onClick={() => setPaletteOpen(!paletteOpen)}
            title={paletteOpen ? 'Collapse the question palette' : 'Show the question palette'}
            aria-expanded={paletteOpen}
          >
            <ChevronIcon direction={paletteOpen ? 'right' : 'left'} />
          </button>

          <div
            className={`test-body__palette${
              paletteOpen ? '' : ' test-body__palette--collapsed'
            }`}
          >
            <Legend counts={counts} />
            <Palette
              questions={state.questions}
              current={current}
              onSelect={(index) => dispatch({ type: 'goto', index })}
            />
          </div>
        </div>
      </main>
      <AppFooter />
    </div>
  );
}
