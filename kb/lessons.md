# Lessons: what went wrong, and the rule each one left behind

> Numbered `L-n`, oldest first. Each is a mistake or a surprise worth remembering, how it
> was found, and the rule followed from then on. A new lesson takes the next number, at the
> foot. **Every team reads the newest twenty before a round starts.**

L-1 to L-15 were gathered on 2026-12-13 from the project's first twenty rounds (the
experiment log in the design notes, the backlog and the commit history), when the project
moved to this method. They are the ones that still apply to every team.

---

## L-1 `2026-10-05` A small model asked to "say a sentence first" writes its tool call as prose

We asked Gemma 4 E2B to speak before calling a tool. It wrote the call's JSON into its
reply instead. Found by reading the reply on the emulator.
**Rule:** the app shows results itself; a model's reply is cleaned of anything that looks
like a call before a person sees it. See L-11 for the same failure in another form.

## L-2 `2026-10-06` Scripted runs against live sites get a device blocked within an hour

Two of three listing sites blocked the emulator's browser after an hour of scripted
loads. Found by the sites' own block pages.
**Rule:** the app never loads a site on its own in a loop; testing reads captured pages;
every restart of an app that opens a site counts as one page load. (R-PROD-2)

## L-3 `2026-10-12` The shopper's own browsing is the source; the app must not act on their page

The app scrolled the page to make lazy images load. The owner, watching: *"You have this
backwards. If I am looking at cards you should be using that information, not
interrupting it."*
**Rule:** never scroll or drive the shopper's page; read what their browsing already
loaded. (DD-R43)

## L-4 `2026-10-12` A disabled control reads as a broken app, and taps that get nothing are signals

The input was disabled until a start button was tapped. The owner tapped the disabled box
several times and concluded the app was broken.
**Rule:** nothing is disabled while the model loads; repeated taps that change nothing are
answered at once and told to the AI. (DD-R42, R-PROD-4)

## L-5 `2026-11-02` Gemma 4 E2B sends `{}` for an object parameter whose fields are not declared

The compare call arrived empty every time until its fields were declared at the top level
of the tool. Found from a log line of each call's shape (keys and types, no values).
**Rule:** declare every field a tool needs; log each call's shape; a component is not done
until the model has called it on a device.

## L-6 `2026-11-02` Labels at the start of a context line come back as the model's reply

A context line starting "browsing:" made the model answer a choice with the single word
"browsing". Found on the emulator.
**Rule:** context reads as description, not labels; the person's own words come last.

## L-7 `2026-11-02` Unit tests pass while the real model fails: the fake model does what the code expects

The compare took four rounds of reading the model's actual call before it worked; no unit
test caught any of them.
**Rule:** model-facing work is done when it is seen working with the real model on a
device or emulator, with the log line that shows it.

## L-8 `2026-11-08` Work reported as on `develop` was on a stale local branch

A round's eleven commits were reported as on `develop`; they were on an old local branch that
was never meant to be pushed. Found when the owner asked about pushing.
**Rule:** check `git branch --show-current` and `git fetch` before the first commit of a
session; report a commit's branch from `git log`, not from memory.

## L-9 `2026-11-10` An emulator that will not boot was starved of CPU, not memory

The project's emulator died at boot three times with QEMU's "hanging thread" watchdog.
Memory was 35 to 48% free throughout; the load was 17 to 20 on 18 cores while another
emulator used four. Found by logging the emulator's memory and CPU every 15 seconds.
**Rule:** when an emulator fails, log its CPU and memory and the machine's load first;
clear stale lock files from killed runs.

## L-10 `2026-11-10` A turn stopped partway makes the engine rebuild the conversation

Stopping the warm-up mid-reply made `flutter_edge_ai` replay the whole history before the
next turn: the first tap took 14 s instead of 2. Found from the engine's own log line.
**Rule:** never stop a model mid-reply to save time; let a short answer finish.

## L-11 `2026-11-10` A prompt example written as a call is copied into the reply as text

`present(action: "focus", target: "c12")` in the instructions came back as the model's
reply. The compare cue, which described its call in words, worked.
**Rule:** describe calls in words in any prompt; never write call syntax as an example.

## L-12 `2026-11-15` Kotlin rounds halves to even; Dart rounds them away from zero

A naive port of the finance math would differ from the Dart version by a cent on exact
halves. Found while porting, and pinned by a test.
**Rule:** a port carries the source's tests and its own rounding helper; both apps must
give the same figure for the same deal.

## L-13 `2026-11-15` A header shipped beside a library can be older than the library

The repository's `engine.h` declared a six-argument function the v0.17.1 library had
changed to take none. Found when the Kotlin bindings did not match the Dart ones.
**Rule:** bind to what the library exports (its generated bindings or symbols), not to a
header that travels with it.

## L-14 `2026-11-15` LiteRT-LM ignores a system instruction wrapped as a JSON message

From Kotlin, the system message sent as JSON was ignored; the model answered off-topic.
Plain text, as the Flutter app passes it, worked. Found by the reply on the simulator.
**Rule:** pass the system instruction as plain text; check a persona by its first reply.

## L-15 `2026-12-13` The public repository named the owner's other project

Notes and comments written for the KMP app named another of the owner's projects as the
source of its layout. The owner had not asked for that and the repository is public.
Found by the owner's instruction for this round, then by a search of the repository.
**Rule:** never name another project in this repository. (R-PUB-1)

## L-16 `2026-12-13` A build command written down as passing had been broken all along

`mobile/docs/KMP.md` gave an iOS build command against a generic simulator. On untouched
`develop` it failed with "Unknown iOS simulator arch: 'x86_64'": a generic simulator build
asks for x86_64, which neither the Kotlin target nor the cached engine library provides.
Earlier rounds had built only for a named arm64 simulator. Found by the mobile team
running the documented command in a clean worktree.
**Rule:** a command written in a team's plan is run as written, in a clean checkout,
before it is called passing. (`mobile/iosApp/project.yml` now excludes x86_64.)

## L-17 `2026-12-13` The same engine has different APIs on each platform, and a library can be built with a newer Kotlin

LiteRT-LM's Android library is not its C API in Kotlin: it has a typed `Message` (no
JSON) and takes the system instruction as a system message. Its AAR is built with Kotlin
2.4 and pulls kotlin-stdlib 2.4.0 into a Kotlin 2.3.21 build, which works only because the
compiler reads one version ahead. Found by reading the AAR's classes with `javap` rather
than writing from memory.
**Rule:** read a library's real API from its artefact before coding against it; when a
dependency's Kotlin is newer than ours, raise our Kotlin before taking its next version.
