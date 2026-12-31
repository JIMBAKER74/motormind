# Motormind: instructions for every agent session

A map, not a manual. This file replaces upstream `flutter_edge_ai`'s agent instructions;
those were written for a package maintainer's release process and do not apply.

## Before you do anything

1. **Know your team.** The first message of a session names it: project, mobile, browser
   or plugin. Each has its own folder and questions file ([`kb/teams.md`](kb/teams.md)).
2. Read [`kb/README.md`](kb/README.md) and [`kb/product.md`](kb/product.md). If the code and
   `kb/` disagree, the code is right: fix `kb/` in the same round.
3. Read the newest twenty entries of [`kb/lessons.md`](kb/lessons.md).
4. Read the newest round of your team's questions file, including every answer, and any
   file of questions addressed to your team by another team.
5. Run `git branch --show-current` and `git fetch` before your first commit (L-8).

## Turning answers into work

- An answer that settles something becomes a numbered rule (`R-AREA-n`) in
  `kb/requirements/`, with the owner's words quoted first, word for word. Never edit an
  answer; never renumber a rule.
- Code, tests and documents change in the same round.
- A test that guards a rule names it: `Guards: R-AREA-n`.

## Asking

- Ask in your team's questions file, not only in chat. Each question: the situation (what a
  shopper or the owner would see), one **Question:** line, the options with your pick, and
  a **default** that holds if nobody answers. One matter per question.
- If a decision is the owner's and you can take the obvious default, take it, build it, and
  ask whether it should change.
- A concern says what would happen, what to do about it, and by when.

## Reporting

- Done means seen: on a device or emulator, or read back from a built file. Say what a
  result depended on that the owner will not have when they open it by hand.
- Before saying a platform or a site "cannot" do something, check the code. If the limit
  is ours, say "not built" and what building it takes.
- A mistake worth remembering becomes a lesson: what we believed, what was true, how it was
  found, and the rule from then on.

## Rules that never bend

1. **Numbers come from code, never from a model** (R-PROD-7, ADR 0002). Finance math lives in
   tested functions: `mobile/core` (Kotlin) and `apps/motormind/packages/vehicle_finance`
   (Dart). The two must give the same figure for the same deal.
2. **Read only what the shopper opens** (R-PROD-2). Never load sites in a loop, collect pages
   the shopper did not open, or get around a site's checks; a site's verification is the
   shopper's to answer. Every restart of an app that opens a site counts as a page load.
3. **Pure cores stay pure.** `mobile/core`, `vehicle_finance` and `advisor_core` import no UI
   and no inference engine.
4. **No secrets in the tree.** Tokens live in secure storage or build-time defines;
   `config.json`, `firebase.env` and `local.properties` are ignored.
5. **This repository is public and names no other project** (R-PUB-1).
6. **No AI co-author line on commits.** The README carries one line on AI assistance.
7. **Comments say why**, in the reader's terms: what a member means, its units, who supplies
   it. No "we", no chat tone, no references to conversations. Log lines never carry page
   content or the shopper's numbers.
8. **Strings and numbers have one home.** Person-facing wording in one place per app; a
   delay, cap or threshold is a named constant with its reason beside it.
9. **Do not edit `packages/`** (upstream `flutter_edge_ai`) unless an app needs a fix; prefix
   such commits `upstream patch:`.

## Where things go

| What | Where |
|---|---|
| What is true now, rules, lessons | `kb/` |
| A team's plan, build steps and status | the team's folder (`mobile/docs/KMP.md`) |
| Architecture decisions | `docs/adr/`, numbered |
| Measurements from devices | `docs/MEASUREMENTS.md` |
| Questions for the owner | the team's questions file, outside this repository |

## Toolchains

Mobile (KMP): Kotlin 2.3.21, AGP 9.4.1, Compose Multiplatform 1.12.1, Gradle 9.8.1, JDK 21;
[`mobile/docs/KMP.md`](mobile/docs/KMP.md). Flutter app: Flutter 3.47 at `~/flutter`;
[`docs/SETUP.md`](docs/SETUP.md).
