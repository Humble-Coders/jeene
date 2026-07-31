# Jeene Web — CBT mock test client

The browser half of **Take Test**. A student picks "On browser" in the Jeene Android app, the app
shows a 6-character code (and a QR of the link), and this site turns that code into a full
computer-based-test experience that mirrors the NTA CBT interface the student will face on exam
day.

React + Vite + TypeScript. Questions, figures, answer keys, and worked solutions all come from the
real `jeene-backend` content API — nothing is mocked.

## Running it

The backend has no CORS middleware and **this project does not modify the backend**, so all calls
go through Vite's dev proxy under `/api`.

```bash
cd /Users/sharnyagoel/AndroidStudioProjects/jeene-backend && source .venv/bin/activate && uvicorn app.main:app --port 8000
```

Then, in another shell:

```bash
npm --prefix web run dev
```

Open http://localhost:5173. To point at a different backend:

```bash
JEENE_API_TARGET=https://<the-render-url> npm --prefix web run dev
```

## The link contract

This is the URL the Android app opens. Only the code is required — everything else has a default,
so the app can start simple and add parameters later.

```
/t/{CODE}?class=11&examId=neet&chapters=phy_11_ch4&concepts=phy_11_ch4_inertia_first_law_statement
         &count=75&minutes=180&types=pyq,mcq
         &exam=NEET-UG%20Mock&subject=Physics&candidate=Sharnya%20Goel
```

**Content selection** — the first three are applied by the backend, not the client:

| Param | Default | Notes |
| --- | --- | --- |
| `{CODE}` | required | 6 chars, `A–Z0–9`. Seeds the paper. |
| `class` | all | `GET /chapters?class_level=` — e.g. `11`. |
| `examId` | all | `GET /chapters?exam=` — e.g. `neet`. The backend checks the chapter's subject is on that exam. |
| `chapters` | all published | Comma-separated `nodes.node_id` values. |
| `concepts` | — | Comma-separated concept node ids. When present the paper is drawn from `GET /concepts/{id}/questions` instead of chapter windows, so a concept can't be missed. Duplicates across concepts are removed. |
| `types` | all types | `mcq`, `pyq`, `ncert_exemplar`, `assertion_reasoning`. |
| `count` | `75` | 1–200. Fewer are used if the filters yield fewer. |
| `minutes` | `180` | 1–600. |

**Display text:**

| Param | Default | Notes |
| --- | --- | --- |
| `exam` | `Jeene Mock Test` | Shown as "Exam Name". Display only — use `examId` to filter. |
| `subject` | derived | Shown as "Subject Name". If omitted it is built from the API's `subject_name` and the chapters actually used: `Physics, Laws of Motion` for one chapter, `Physics, Class 11 Full Syllabus` for many. |
| `candidate` | `Jeene Candidate` | Shown as "Candidate Name". |

**The code seeds the paper deterministically.** The same code always rebuilds the same 75
questions, which is what lets a code travel from the phone to the browser with no server-side
session store. It is a paper selector, not a credential — see "Not done yet" below.

## How a paper is assembled

The backend has no test/paper endpoint (the PRD puts the practice loop in v1.1), so the paper is
composed client-side in `src/api/paper.ts`:

1. `GET /chapters?class_level=&exam=`, then narrowed by `chapters` if given.
2. One `limit=1` probe per chapter to learn its question count.
3. One seeded random window (`limit≤100`) per chapter — the backend caps `limit` at 100.
4. Seeded shuffle of the pool, trimmed to `count`.

With `concepts`, steps 2–3 are replaced by one `GET /concepts/{id}/questions` per concept. The
`concept_ids` now returned on every question are used to attribute each one back to its chapter.

Grading (`src/state/grading.ts`) runs **only after submission**, calling
`GET /questions/{id}/answer` with a concurrency of 8. That endpoint is the sole source of correct
answers, and it is never touched while the paper is in progress. NEET marking: **+4 / −1 / 0**.

> **Only published content is served.** As of backend `4b7e538`, every content query filters
> `status = 'published'`. That is currently **3 chapters / 404 questions** (`phy_11_ch1`,
> `phy_11_ch4`, `phy_11_ch11`) out of 13 chapters and 1,556 rows — the rest are still `draft`.
> A 75-question paper still builds fine, but a `chapters=` filter naming a draft chapter shows
> "No chapters matched this test code."

## Screens

| Screen | File |
| --- | --- |
| Code entry (6 boxes, paste-a-link support) | `src/screens/CodeEntry.tsx` |
| General instructions + declaration gate | `src/screens/Instructions.tsx` |
| The test itself (palette, legend, timer, actions) | `src/screens/TestScreen.tsx` |
| Exam Summary + submit confirmation | `src/screens/ExamSummary.tsx` |
| Score card + reviewable answer table | `src/screens/ScoreCard.tsx` |

Question-status semantics match the real CBT exactly (`src/state/testState.ts`):

- Arriving on a question marks it **Not Answered** (orange) immediately.
- **Save & Next** stores the response → **Answered** (green).
- **Save & Mark for Review** stores it and flags it → **Answered & Marked** (purple + green tick);
  still counted for evaluation.
- **Mark for Review & Next** flags without saving → **Marked** (purple).
- **Clear** wipes both the on-screen selection and the stored response.
- Navigating away without saving **discards** the unsaved selection.

The clock is derived from elapsed wall-clock time, not counted ticks, so a backgrounded tab can't
hand back extra minutes. At `00:00:00` the paper submits itself.

## Deliberate departures from the reference screenshots

- **Jeene branding in the header, not NTA / Ministry of Education.** The layout, colours, controls
  and behaviour are reproduced; the government logos and agency names are not, because the page
  would otherwise present itself as an official NTA product. Swap `BrandHeader` in
  `src/components/Chrome.tsx` for whatever header you want.
- **The logo is the real artwork if you supply it.** `JeeneLogo` loads
  `web/public/jeene-logo.png` and uses the file as-is, scaled to the header's 64px height with
  the aspect ratio locked (no cropping, no distortion). If that file is absent it falls back to a
  vector stand-in, so the header never shows a broken image. For a different filename or format,
  change `LOGO_SRC` in `src/components/JeeneLogo.tsx`.
- **One section, no section top-bar.** The content database is Physics class-11 only right now, so
  a Physics/Chemistry/Biology section bar would be fiction. Instructions 10–12 were reworded to
  describe the paper that actually exists.
- **Obvious typos in the original instructions were corrected** ("evalution", "apperes",
  "summery").
- **A marking-scheme line and an optional "Show question & solution" toggle were added** — the
  toggle is off by default, so the score card matches the reference until you ask for detail.
- The language selector is present and wired, but only English is selectable; content is
  English-only today.

## Not done yet

- **The code is not a credential.** With no auth in the backend and no session store, any
  well-formed 6-character code opens a paper. Making a link genuinely private needs a backend
  session endpoint (and eventually Firebase-UID binding), which was out of scope here.
- **No resume after a refresh.** Reloading mid-test rebuilds the same paper but loses answers and
  restarts the clock; `beforeunload` warns first. Whether a refresh *should* be allowed to resume
  is a product call — at home it also resets the clock, which is a cheat vector.
- **No attempt is recorded.** Nothing is written anywhere; the score card is the whole output.
- **The backend now has the endpoints that would fix both of the above** (added in `4b7e538`,
  after this client was written): `POST /attempts` grades server-side and takes
  `include_solution: false` plus a `session_id`, so the key never reaches the browser mid-test;
  `POST /auth/session` + `GET /auth/me` give Firebase-backed identity; `GET /progress` reports
  accuracy and coverage. Moving the client onto these needs no backend change — just token
  handling and per-question submission instead of the bulk grade at the end.
- Deployment: `npm run build` emits a static `dist/`, but it will need a real API origin
  (`VITE_API_BASE`) plus CORS on the backend, or a same-origin reverse proxy.
