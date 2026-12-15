# ADR-003 — Singleton for the payment provider connection

**Status:** Rejected
**Date:** 2026-12-15
**Implemented by:** — (no code)

## Context

Every payment and refund goes through one external Payment Provider: the first payment when booking (UC-01 step 5, FR-05), the price difference when a booking is changed (UC-03 step 5, FR-14), and the refunds when a guest or owner cancels (UC-02 step 5 and flow C2, FR-11, FR-18). `Payment.pay(...)` and `Refund` both need a connection to it.

Because there is exactly one provider today, we considered a **Singleton** `PaymentGateway`: a private constructor and a static `getInstance()`, so that `Payment` and `Refund` reach the same connection from anywhere without passing it around.

## Decision

We do **not** use Singleton for the payment provider. `Payment` and `Refund` get the connection they use passed in (as a constructor or method parameter of type `PaymentGateway`).

The reasons are not "not relevant" — Singleton would solve the access problem, but it costs more than it saves here:

- **Testing.** Our acceptance criteria need payments that fail (AC-05.2, AC-08.2, UC-01 flow A, UC-02 flow B, UC-03 flow D). With a Singleton, every test talks to the one real instance; we cannot easily swap in a fake gateway that declines a payment.
- **More than one provider is likely.** D-03 allows credit card and PayPal. Kojenwerk may well use two different providers for them. The slides name exactly this drawback: "significant redesign if singleton class later gets many instances".
- **Hidden dependency.** `Payment.pay()` would use a global object that does not appear in its signature or in the class diagram — against our low-coupling goal.
- **Nothing breaks if there are two instances.** Two objects talking to the same provider do no harm; there is no shared state that must exist only once.

## Alternatives considered

- **Pass the gateway in (chosen).** One object is created at start-up and handed to whoever needs it. Tests pass a fake.
- **Static methods on a `PaymentGateway` class.** Same problems as Singleton, and no polymorphism at all.

## Consequences

**What would have to be true for Singleton to fit:** the system would have to *require* exactly one shared instance — for example, a provider that allows only one open session per merchant account, or a rate limit that one shared object must count. Then a second instance would cause real errors, and the guarantee of Singleton would be worth its cost.

**Because we rejected it:** adding a second provider (e.g. a separate PayPal gateway) means one new class implementing `PaymentGateway`, and no change for the classes that use it. The price is that whoever creates `Payment` and `Refund` objects must hand them the gateway.
