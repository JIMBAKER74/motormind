# Motormind

> **An exploratory demonstration, not a product.** It tries an idea on real phones and
> browsers, finds out what breaks, and writes down what was learned. Nothing here is
> advice about buying a vehicle, and every finance figure is illustrative.

**Car shopping, presented for the shopper.** Searching for a car means reading many sites,
each laid out the way its business wants it seen. Motormind presents the data a shopper is
looking at in the shopper's terms instead: their listings side by side, filtered by what
they care about, with the costs worked out by tested code. It reads only what the shopper
opens, in their own browser, and takes nothing else.

**How the AI is arranged.** A central AI does the reasoning. An on-device model is its
helper: it reads the page, helps filter, and tells the central AI what the shopper is
doing but not saying, such as what they tap and what they spend time on. Numbers never
come from a model. The product in a page: [`kb/product.md`](kb/product.md).

**Three teams** work on the same question, how to make car shopping better this way, each
in its own folder:

| Team | Folder | What it is | Status |
|---|---|---|---|
| Mobile | [`mobile/`](mobile/) | The phone app, Kotlin Multiplatform on Android and iOS | Runs Gemma on-device and the shared finance core on Android (emulator) and iOS (simulator); not yet on a real phone |
| Browser | [`browser/`](browser/) | A concept browser built for car shopping | concept, no code |
| Plugin | [`plugin/`](plugin/) | A concept extension for the browser a shopper already uses | concept, no code |

How the teams work, and the rules every session follows: [`AGENTS.md`](AGENTS.md) and
[`kb/`](kb/README.md). The project is built with AI coding agents under a written method:
the owner's answers become numbered rules, the code cites them, and the mistakes become
lessons ([`kb/lessons.md`](kb/lessons.md)).

## The Flutter app (the earlier version)

The rest of this page describes the first version, a Flutter app in
[`apps/motormind`](apps/motormind), which stays as the reference until the Kotlin
Multiplatform app replaces it. In it, the on-device model also composed the screen from a
registry of components ("dynamic design"); that is now treated as tooling, and paused for
the on-device model ([`kb/requirements/product.md`](kb/requirements/product.md), R-PROD-5
and R-PROD-6).

An on-device AI companion for finding and financing a personal vehicle, built in Flutter.
The language model runs **on the phone**. The financial math runs in **deterministic,
unit-tested Dart**. The app is **a tool, not a salesperson**: it does not sell, lease,
finance or refer, and it is paid by no one for any transaction. The use case comes from
Deloitte's *The AI Dossier* (2026) ([docs/DELOITTE_MAPPING.md](docs/DELOITTE_MAPPING.md));
Motormind is not affiliated with or endorsed by Deloitte.

### Analytics and the Firebase key

The app can report anonymous usage counts to Firebase Analytics. The Firebase project identifiers (an API key, app id, sender id and project id) are supplied at build time from a local `firebase.env` file and are not in this repository; without the file, analytics is a no-op and the app runs normally. Google's documentation is explicit that these identifiers are [public by design](https://firebase.google.com/docs/projects/api-keys): they name a project, and access is governed by IAM, Firebase Security Rules and App Check, not by secrecy. They are kept out of the repository for two other reasons. A clone that builds from source should report to its own project, or to nobody, rather than to mine. And an identifier that looks like a secret gets flagged as one by every automated scanner and by most reviewers, which is a conversation that costs more than it is worth. The key in use is restricted in Google Cloud to the Analytics and Installations APIs and to this app's package and signing certificate. Builds I distribute carry it; the repository does not. No analytics parameter may carry free text or a number; see `lib/services/analytics.dart`.

### Experimental status

The vehicle use case is the carrier; the thesis is dynamic design, and it is a prototype.
A reviewer should expect rough edges in every session: a model that goes quiet, a page a
site serves differently than yesterday, a layout decision that lands a second late. Those
are the material of the project, and the experiment log in the design notes records them
rather than hiding them. What the pieces are, honestly:

- **Stable and tested:** the finance math (`vehicle_finance`), the narration and input
  guards, the closed tool switch, the disclosures, the reading recipes with their
  self-check, the captures workflow.
- **Prototype, working:** the component registry and the `present` protocol (the model
  can show a card; it cannot yet replace, collapse or bring forward one already on
  screen); the display decision table; the Cards stage with attributed, tappable tiles.
- **Prototype, built but unproven:** the display agent as a second session of the same
  model. It is off by default, and its cost was first measured on real hardware in
  [docs/MEASUREMENTS.md](docs/MEASUREMENTS.md); emulator timings are not representative.
- **Designed, not built:** the model's context contracts (a per-turn context record, an
  active-component list, change operations instead of rebuilds, named regions, goal
  lines). Today the model is told a once-built system instruction plus one hidden line
  per turn about the filters and the listings. Expect these contracts, and the tool and
  component shapes that go with them, to change.
- **Not started:** a composition grammar, viewport and posture awareness, proposals
  learned from what the person taps, the hosted recipe-repair service.

The decisions taken so far are in [ADR 0006](docs/adr/0006-generative-ui.md) and
[ADR 0008](docs/adr/0008-display-agent-and-cards-stage.md). The design notes and the
experiment log live outside the repository until they stabilize.

### What it does

- **Converses** about what the buyer needs, wants and can afford, in a tone the buyer
  picks (practical, stretch, just for fun, detailed budgeting). Income, credit band,
  trade payoff and payment ceiling never leave the device.
- **Computes, never guesses.** Payment, amortization, lease versus buy, trade equity
  including negative equity, affordability warnings and rough cost of ownership come from
  pure Dart functions. The model extracts inputs and explains outputs. Two guards enforce
  it: a narration guard rejects any number the model wrote that no tool returned, and an
  input guard refuses a calculation whose inputs the person never gave, so the model asks
  instead of inventing an income ([ADR 0002](docs/adr/0002-model-never-does-arithmetic.md)).
- **Composes the screen (prototype).** The model asks for a component from a registry
  (payment card, fullscreen breakdown, compare, question chips) and a surface (docked or
  fullscreen); the person can override; a pin is planned.
- **Browses with the buyer.** The top of the screen is a web pane showing a curated listing
  site (EchoPark by default). It is the person's browser: they scroll, tap, and answer any
  verification a site shows. The assistant reads only the page they have open, pulls
  listings and figures out of it, and can open a site's filtered results page for a stated
  budget and body style. Figures found on a page become labeled inputs. Reading is a
  per-site JSON recipe with a self-check; a captured page is how a broken recipe gets fixed
  ([ADR 0007](docs/adr/0007-reading-recipes-as-data.md)).
- **Decides the layout at runtime (prototype).** Which card is on the stage, whether the
  filters card is open, how much of the screen the page gets: a rules table decides from
  screen state, and a second session of the same model can take the rows over; that
  session is off by default
  ([ADR 0008](docs/adr/0008-display-agent-and-cards-stage.md)).
- **Lets the user pick the model.** A short catalog of on-device models (Gemma 4 E2B
  default), downloaded from the public litert-community catalog, switchable at runtime.
  See [docs/MODELS.md](docs/MODELS.md).
- **Discloses before and during use.** A short disclaimer gate, long-form disclosures one
  tap away, and assumptions beside every number.

Planned, not built: form filling on approved sites with a preview and a confirm every
time; the disclosures on the web; a light model for older phones.

### What it does not do

- Sell, lease, finance, or pass information to any lender or dealer.
- Pull credit or enter Social Security, account or payment details anywhere.
- Quote a rate as fact. Rates are illustrative, dated, labeled and editable.
- Promise anything. Sales language in a reply raises a visible flag.

Advertising, if any, is a build-time flavor with a fixed, labeled slot that never touches
results or ranking. The demo build has none.

## Repository layout

| Path | What it is |
|---|---|
| `AGENTS.md`, `kb/` | The map every session reads, and what is true now: the product, the rules, the lessons, how the teams work |
| `mobile/` | The mobile team: the Kotlin Multiplatform app (`core`, `engine`, `shared`, `iosApp`) |
| `browser/`, `plugin/` | The browser and plugin teams' concepts |
| `apps/motormind/` | The Flutter app (the earlier version), with its pure Dart packages `vehicle_finance` and `advisor_core` |
| `packages/` | Upstream `flutter_edge_ai` packages the Flutter app uses |
| `docs/` | Architecture decisions, measurements, setup and the Flutter app's docs ([index](docs/README.md)) |
| `BACKLOG.md` | The Flutter app's epics and stories |

This repository is a trimmed fork of [DenisovAV/flutter_edge_ai](https://github.com/DenisovAV/flutter_edge_ai)
(formerly `flutter_gemma`), the on-device LLM toolkit for Flutter.
[docs/UPSTREAM.md](docs/UPSTREAM.md) explains the relationship.

## Building and running

The Kotlin Multiplatform app: [mobile/docs/KMP.md](mobile/docs/KMP.md).

The Flutter app's toolchain install is in [docs/SETUP.md](docs/SETUP.md). The two Dart packages run on the
Dart VM alone; the app's widget tests need Flutter.

```bash
cd apps/motormind/packages/vehicle_finance && dart pub get && dart test
```

```bash
cd apps/motormind/packages/advisor_core && dart pub get && dart test
```

```bash
cd apps/motormind && flutter pub get && flutter analyze && flutter test
```

Running on a device or emulator, including the emulator GPU modes the web pane needs, is
in [docs/SETUP.md](docs/SETUP.md).

## Attribution and license

Upstream `flutter_edge_ai` is MIT licensed, copyright Sasha Denisov. See [LICENSE](LICENSE).
Project-specific code and documentation are by James Baker, built with AI coding
assistance; the architecture, product decisions and review are his.
