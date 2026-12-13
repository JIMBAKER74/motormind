# Rules: the product and how it is built

Numbered `R-AREA-n`. The owner's words, where given, are quoted first, unedited; what they
mean for the work follows. A rule is never renumbered: a changed rule gets a new number,
and the old one says what replaced it.

---

## R-PROD-1 The shopper sees their data, not the site's layout

> "During the car buying process, searching requires presenting data for the user, not
> presenting the website as the business wants it presented." (owner, 2026-12-13)

Listings, prices, mileage and costs are shown in the shopper's terms: side by side,
filtered and ordered by what they care about. A site's own page stays one tap away.

## R-PROD-2 Read what the shopper opens; take nothing else

> "The business shouldn't care, as long as we are not trying to steal their data, which we
> aren't. We are trying to use AI to personalize the shopping experience." (owner,
> 2026-12-13)

Motormind reads pages the shopper has open, in the shopper's browser, to present them for
that shopper. It does not collect pages the shopper did not open, run sites in a loop,
keep a site's data for any other use, or get around a site's checks. A site's
verification is the shopper's to answer.

## R-PROD-3 The reasoning AI is central

> "And the AI can be centralized." (owner, 2026-12-13)

The AI that reasons about the shopper's goal, what to show and what to ask runs as a
central service, not only on the device. Which service, and what may be sent to it, are
open questions in the project's questions file.

## R-PROD-4 The on-device model is the central AI's helper

> "I like the edge AI as a helper concept, but I think getting it to produce the UI is too
> much right now. But I think it could read the website and help filter, or act as an
> invisible prompter to the backend AI, explaining things that the user is not vocalizing,
> like the buttons being pressed, what they spend time looking at, etc." (owner,
> 2026-12-13)

The on-device model may read the page, help filter, and describe to the central AI what
the shopper does without saying it: what they tap, open, return to and linger on.

## R-PROD-5 The on-device model does not build the screen, for now

> "getting it to produce the UI is too much right now" (owner, 2026-12-13)

Work in which the on-device model composes the interface (the component registry and the
`present` operations in [`dynamic_design.md`](dynamic_design.md)) is paused for the
on-device model. Those requirements stay as written; whether they move to the central AI
is an open question.

## R-PROD-6 Dynamic design is the tooling, not the concept

> "But I think 'dynamic design' not the core concept, it's just the tooling." (owner,
> 2026-12-13)

The teams' goal is a better car-shopping experience. Dynamic design is one means to it,
judged by what it does for the shopper.

## R-PROD-7 Numbers come from code, never from a model

Carried from [ADR 0002](../../docs/adr/0002-model-never-does-arithmetic.md) (2026-10-04).
Every figure shown is computed by tested code and carries its assumptions; a model may
choose what to show and explain it, never produce the number.

---

## R-TEAM-1 Three teams, each in its own folder

> "I'd like those 3 teams to focus on how to create a better car shopping experience
> through the concept here" ... "The different 'teams' - mobile app, browser and plugin -
> need their own folders. I might also create submodules for them, to follow the
> pattern." (owner, 2026-12-13)

`mobile/`, `browser/` and `plugin/` at the repository's root, each self-contained enough
to become its own repository. How they work together: [`../teams.md`](../teams.md).

## R-MOB-1 The mobile app is Kotlin Multiplatform on Android and iOS

> "KMP shows a lot of promise where Flutter and React Native don't, primarily in that it is
> native to at least one platform. That helps a lot. Next is the Android side. I'd like
> this to swap to KMP." (owner, 2026-12-13)

The Kotlin Multiplatform app in `mobile/` replaces the Flutter app in `apps/motormind`,
which stays as the reference until the new app does what it did
([ADR 0009](../../docs/adr/0009-kotlin-multiplatform-sibling.md)).

## R-PUB-1 The public repository names no other project

> "The 'motormind' project is public, so I don't want this process to include anything from
> [the owner's other project] specifically, I just want the model and process to be
> followed." (owner, 2026-12-13; the project's name is withheld here by this rule)

The method is followed; no other project's names, files or decisions are copied in.
