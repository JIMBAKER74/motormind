# Motormind: knowledge base

What is true now. Read this before answering a question about how something works, and
before changing it. The code outranks this folder; this folder outranks every other
document. When they disagree, fix the lower one in the same round. Every page says what
is not built as plainly as what is.

## Start here

| I want to know | Page |
|---|---|
| What Motormind is, who it is for, what it never does | [product.md](product.md) |
| The teams, their folders, and how they work together | [teams.md](teams.md) |
| What went wrong before, and the rule each mistake left | [lessons.md](lessons.md) |

## The rules

| I want to know | Page |
|---|---|
| The product and how it is built (`R-PROD`, `R-TEAM`, `R-MOB`, `R-PUB`) | [requirements/product.md](requirements/product.md) |
| Dynamic design, the tooling (`DD-R`), with status and device dates | [requirements/dynamic_design.md](requirements/dynamic_design.md) |

Rules are numbered `R-AREA-n` and never renumbered; the owner's words are quoted first.
Tests that guard a rule will name it (`Guards: R-AREA-n`); that map does not exist yet.

## The teams' own pages

| Team | Start at |
|---|---|
| Mobile (Kotlin Multiplatform) | [../mobile/README.md](../mobile/README.md), then [../mobile/docs/KMP.md](../mobile/docs/KMP.md) |
| Browser (concept) | [../browser/README.md](../browser/README.md) |
| Plugin (concept) | [../plugin/README.md](../plugin/README.md) |

## Decisions and records

| I want to know | Page |
|---|---|
| Architecture decisions, numbered | [../docs/adr/](../docs/adr/) |
| What was measured on devices, and how | [../docs/MEASUREMENTS.md](../docs/MEASUREMENTS.md) |
| The earlier Flutter app: architecture, setup, models | [../docs/README.md](../docs/README.md), [../BACKLOG.md](../BACKLOG.md) |

## Not built

- The central AI (R-PROD-3): no service, no choice of provider, no contract yet.
- The on-device model as the central AI's helper (R-PROD-4): the Flutter app's per-turn
  context record (what changed, what the shopper tapped) is its nearest ancestor.
- The browser and the plugin: concepts with no code.
- A map from rules to the tests that guard them.
