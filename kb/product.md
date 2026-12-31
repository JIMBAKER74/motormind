# What Motormind is, in a page

**Last changed 2026-12-13**, from the owner's direction that day. The numbered rules behind
each line are in [`requirements/product.md`](requirements/product.md).

## The problem

Shopping for a car means searching many sites, each laying out its listings the way the
business wants them seen: its order, its filters, its promotions, its page. The shopper
has to translate every site into what they are actually deciding: which of these cars,
at what cost, against the others they have seen.

## What Motormind does

Motormind presents the data a shopper is looking at **for the shopper**: their listings,
side by side, filtered by what they care about, with the costs worked out. The owner:
*"searching requires presenting data for the user, not presenting the website as the
business wants it presented."* It uses AI to personalize the shopping experience.

It reads only what the shopper opens, in the shopper's own browser. It does not take a
site's data for any other use.

## How the AI is arranged

- **A central AI does the reasoning.** It knows the shopper's goal, what they have seen,
  and what each listing offers, and it decides what to show and what to ask.
- **An on-device model is its helper.** It reads the page, helps filter, and acts as an
  *invisible prompter*: it tells the central AI what the shopper is doing but not saying,
  such as which buttons they press and what they spend time looking at.
- **The on-device model does not build the screen**, for now. The earlier work had it
  compose the interface from a component registry; the owner judged that *"too much right
  now"*.
- **Numbers come from code, never from a model.** Payments, totals and comparisons are
  computed by tested functions and shown with their assumptions
  ([ADR 0002](../docs/adr/0002-model-never-does-arithmetic.md)).

**Dynamic design is the tooling, not the concept.** Composing the screen from what the
shopper is doing is how Motormind presents things; the concept is the shopping experience
it makes possible.

## Who builds it

Three teams, each in its own folder, all working on the same question: how to make car
shopping better this way. How they work together is in [`teams.md`](teams.md).

| Team | Folder | What it explores |
|---|---|---|
| Mobile | [`../mobile/`](../mobile/) | The phone app, Kotlin Multiplatform on Android and iOS |
| Browser | [`../browser/`](../browser/) | A concept browser built for car shopping |
| Plugin | [`../plugin/`](../plugin/) | A concept extension for the browser a shopper already uses |

## What it never does

- Sell, lease, finance or refer, or pass information to any lender or dealer. It is paid
  by no one for any transaction.
- Present a model-written number, or a rate as fact. Rates are illustrative, dated and
  labeled.
- Get around a site's checks. A verification a site shows is the shopper's to answer.
- Load sites on its own in a loop, or collect pages the shopper did not open.

## Where it stands

A demonstration, not a product. The Flutter app in [`../apps/motormind`](../apps/motormind)
is the earlier version and the reference until the Kotlin Multiplatform app replaces it.
The browser and plugin teams are concepts with no code yet.
