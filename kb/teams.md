# How the teams work together

**Last changed 2026-12-13.** Each team is an agent session (or a series of them) with its own
folder. The owner decides; the teams build and ask. The method: the owner's answers
drive the specification, and the specification drives the engineering. An agent is made
to ask in writing instead of filling a gap with an assumption, and each answer becomes a
numbered rule the code cites and a test checks.

## The teams

| Team | Folder | Builds | Asks the owner in |
|---|---|---|---|
| **Project** (the organizer) | the repository's root: `AGENTS.md`, `kb/`, `docs/` | the shared rules, the knowledge base, the decisions that touch more than one team, alignment between the teams | the project's questions file |
| **Mobile** | [`mobile/`](../mobile/) | the Kotlin Multiplatform app, Android and iOS | the mobile questions file |
| **Browser** | [`browser/`](../browser/) | a concept browser for car shopping | the browser questions file |
| **Plugin** | [`plugin/`](../plugin/) | a concept extension for an existing browser | the plugin questions file |

The questions files are kept **outside this public repository**, beside it on the owner's
machine. A team's questions file is started the first time that team has a question.

## The files, each with one job

| File | Its one job | Where |
|---|---|---|
| `kb/` | What is true now: the product, the rules, how things work, the lessons. The authority after the code | here |
| A questions file | Only what needs the owner's decision, or stands in the way | outside the repo, one per team |
| `kb/requirements/` | The numbered rules (`R-AREA-n`), with the owner's words quoted first | here |
| `kb/lessons.md` | Mistakes worth remembering, and the rule each one left | here |
| A team's plan | What the team is building, how to run it, where it stands | in the team's folder, e.g. `mobile/docs/KMP.md` |
| A contract | What one team's code promises another's, when two teams' code meets | `docs/contracts/`, started when first needed |

When documents disagree, the order of authority is **the code, then `kb/`, then everything
else**. A document that says something the code does not do is wrong, however recent.

## The round

1. The owner answers in a questions file, then starts the round with a prompt that says
   where the answers are and repeats what matters most.
2. The team reads: `AGENTS.md`, `kb/README.md`, the newest twenty lessons, the newest round
   of its questions file with every answer, and any question addressed to it by another
   team.
3. Each answer that settles something becomes a numbered rule in `kb/requirements/`, with
   the owner's words quoted first. The answer itself is never edited.
4. The team does the work: code, tests and documents in the same round.
5. It checks the work the way a person will: on a device or emulator, or read back from a
   built file. "It built" is not done.
6. It asks: new questions and concerns at the top of its questions file.
7. It reports what was done, what was seen, and what was not checked.

## Questions

- Every question and every answer is written down. A question asked in a conversation is
  written into the team's file with its answer, in the same round.
- A question goes in the file of the team it is about. One that touches more than one team,
  or how the project runs, goes in the project's file.
- Each question gives the situation (what a shopper or the owner would see), then one
  **Question:** line, then the options with the team's pick, then a **default** that holds
  if the owner says nothing. An open one reads `**Response:** _(open)_`.
- A concern says what would happen, what to do about it, and by when. One that cannot be
  acted on yet becomes a row in the team's plan, with what it waits on.
- A questions file's order: this round's context (ten lines at most), new questions, new
  concerns, earlier ones still open (each re-read against the work: asked again in today's
  words, or closed in one line saying what overtook it), then answered, newest first.

## Between teams

- A team that needs something from another writes it in `<ASKER>_TO_<ASKED>.md` beside the
  questions files, one file for each pair and direction. The asked team answers beneath.
  Each team reads the files addressed to it at the start of each round.
- What two teams cannot settle goes to the owner, from the team that needs it, in its own
  questions file.
- The project team reads what teams ask each other for what it means to the third team, and
  records anything shared in `kb/`.

## Commits

- Work lands on `develop` first; `main` follows by a merge. Each team commits only its own
  folder, plus a lesson in `kb/lessons.md` when it has one.
- Name the files in each commit (`git commit -m "..." -- <paths>`); never `git commit -a`
  in a checkout another session is using. A team working beside another uses its own
  `git worktree` and branch, merged into `develop` with `--no-ff`.
- No AI co-author line on commits (`AGENTS.md`).
