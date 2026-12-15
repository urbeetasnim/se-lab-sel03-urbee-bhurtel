# ADR-002 — Decorator for the total price with taxes and fees

**Status:** Accepted
**Date:** 2026-12-15
**Implemented by:** Sharaf Tasnim Urbee

## Context

Before payment, the guest must see the total price of the stay including all taxes and fees, and must never be asked to pay more afterwards (FR-04, AC-04.1, AC-04.2, UC-01 step 2). The same total goes on the `Invoice` ("total including taxes and fees").

The total is built in layers: the base price is `nights × bookedPricePerNight` of the `Booking` (D-09). On top of that come charges that are not the same for every booking:

- a city tax such as the Hamburg tourism tax (AC-04.1) — but Kojenwerk's hotels are spread over Hamburg and northern Germany, and each city has its own tax, or none;
- fees, e.g. a service fee of the platform.

In our Lab 2 class diagram, `Invoice` only has the attribute `total : double`, and no class is responsible for calculating it. If one method calculated everything with `if (city == "Hamburg") … else if …`, every new city or fee would mean editing that method, and every combination of charges would have to be written out.

## Decision

We apply the **Decorator** pattern: each tax or fee wraps the price below it and adds its own share.

| Pattern role | Our class | What it does |
|---|---|---|
| Component (interface) | `StayPrice` | Declares `total() : double` and `description() : String` |
| ConcreteComponent | `BasePrice` | `nights × bookedPricePerNight` of the `Booking` |
| Decorator (abstract) | `PriceDecorator` | Implements `StayPrice` and holds the wrapped `StayPrice` |
| ConcreteDecorator | `TourismTaxDecorator` | Adds the city's tourism tax (percentage of the wrapped price) |
| ConcreteDecorator | `ServiceFeeDecorator` | Adds the platform's service fee |

`Booking` builds the price once, e.g. `new ServiceFeeDecorator(new TourismTaxDecorator(new BasePrice(booking), 0.05))`, shows `total()` before payment (UC-01 step 2), and `Invoice` stores the same `total()` when it is issued. `description()` lists every layer, so the guest sees how the total is made up.

## Alternatives considered

- **One calculation method with conditionals** (in `Booking` or `Invoice`). The simplest at first, but every new city tax or fee means editing it, and the rules for all cities collect in one place.
- **Subclasses of the price per combination** (`HamburgPriceWithFee`, `KielPriceWithoutFee`, …). The number of classes grows with every combination — the "exponential" problem the slides describe for Decorator.
- **A list of surcharges added in a loop.** Works for simple additions, but a percentage tax on top of a fee and a fee on top of a tax give different results; Decorator makes the order explicit and keeps each rule in its own class.

## Consequences

**Easier**

- **A new tax or fee is one new class.** For example, a Lübeck city tax or a cleaning fee means one new class extending `PriceDecorator`. There are no edits to `BasePrice`, `Booking` or `Invoice`.
- Charges can be combined per hotel or city at runtime, without a class for every combination.
- Each charge can be tested on its own.

**Harder**

- More small classes and objects; a reader must follow the wrapping to see how the total comes about.
- The order of wrapping matters (a tax calculated before or after the fee); it must be decided and documented in one place.
- The decorated price must be fixed when the guest pays: if a tax rate changes later, the booking must keep its total (same idea as D-09). We store the result in `Invoice`, not the decorator chain.
