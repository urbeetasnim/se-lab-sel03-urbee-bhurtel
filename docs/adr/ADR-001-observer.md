# ADR-001 — Observer for booking notifications

**Status:** Accepted
**Date:** 2026-12-15
**Implemented by:** Krish Bhurtel

## Context

Whenever a booking changes, other people have to be told about it. Today this happens in several places in our use cases:

| When | Who is told | Source |
|---|---|---|
| A booking is confirmed after payment | Guest (confirmation and receipt) | UC-01 step 7, FR-06 |
| A guest cancels | Owner (informed), guest (cancellation confirmation) | UC-02 steps 6–7 |
| An owner cancels | Guest (informed automatically) | UC-02 flow C2, FR-17, FR-18, D-05 |
| A booking is changed | Guest (confirmation of the change) | UC-03 step 7, FR-13, FR-14 |

In our Lab 2 class diagram, nobody is responsible for this. If `Booking` itself sent the messages in `confirm()` and in the cancel and change code, it would have to know every receiver and every channel (email now; maybe SMS, a support alert or an owner app later). Each new receiver would mean editing `Booking`, the class that holds our most important rules (D-03, D-07, D-09). The number of receivers can also differ per event: the owner cares about cancellations, but not about a guest's receipt.

## Decision

We apply the **Observer** pattern. `Booking` is the subject; everyone who must react to a change of a booking is an observer.

| Pattern role | Our class | What it does |
|---|---|---|
| Subject | `Booking` | Keeps a list `observers : List<BookingObserver>`; offers `attach(o)` and `detach(o)`; calls `notifyObservers(event)` after every state change: in `confirm()`, when it is cancelled, and when it is changed |
| Observer (interface) | `BookingObserver` | Declares `update(booking : Booking, event : String) : void` |
| ConcreteObserver | `GuestNotifier` | Sends the guest the confirmation, receipt, change confirmation and cancellation message |
| ConcreteObserver | `OwnerNotifier` | Informs the owner of the hotel when a booking of their room is cancelled (UC-02 step 6) |

The event says what happened (`CONFIRMED`, `CHANGED`, `CANCELLED_BY_GUEST`, `CANCELLED_BY_OWNER`); each observer decides itself which events it reacts to. The observers find the receiver through the booking (`booking → guest`, `booking → room → hotel → owner`), so the subject does not pass contact data around.

## Alternatives considered

- **`Booking` sends the messages directly.** The shortest communication chain, but `Booking` would depend on every receiver and channel, and its rules would mix with message formatting. This breaks high cohesion and "identify what varies and separate it" (Design Patterns 1).
- **A controller/service class calls the notifier after each use case.** Keeps `Booking` clean, but every use case (book, change, guest cancel, owner cancel) must remember to call every notifier. A forgotten call means a guest who is never informed (D-05) — the rule is not in one place.
- **Java's built-in `java.util.Observable`.** Rejected because `Booking` would have to extend `Observable`, and `setChanged()` is protected — the slides name this as a violation of "favour composition over inheritance". Our own `BookingObserver` interface avoids it.

## Consequences

**Easier**

- **A new receiver or channel is one new class.** For example, an SMS to the guest or an alert to Kojenwerk support when a refund fails (UC-02 flow B) means one new class `SmsNotifier implements BookingObserver` (or `SupportNotifier`) and one `attach(...)` call. There are no edits to `Booking`, `GuestNotifier` or `OwnerNotifier`.
- `Booking` keeps only its business rules; notifications can be tested on their own with a fake observer.
- Subject and observers are loosely coupled: `Booking` only knows the `BookingObserver` interface.

**Harder**

- The flow is less visible: reading `confirm()` no longer shows who is informed. The order of notifications is not defined.
- Someone must attach the observers to every booking (for example when the booking is created); if that is forgotten, nobody is informed.
- If an observer fails (e.g. the mail server is down), it must not stop the booking from being confirmed — `notifyObservers` must catch errors per observer.
- A new kind of event (e.g. `EXTENDED` for FR-15) means checking every observer for whether it must react.
