# Reference App — Domain Model (Lab 2)

> AI-assisted (Claude): Claude read the reference app's source code (package `com.stayhub`), listed the domain classes, drafted sections 1–4 with the file and class evidence, and drew the Mermaid sketch in section 3. Reviewed by Urbee — Urbee opened Room.java, AvailabilityService.java and BookingService.java in the reference app and checked the claims in sections 2 and 4 against the code. See PROMPTS.md (Lab 2).

All paths are relative to `src/main/java/com/stayhub/`.

## 1. Domain classes

Package `domain/` holds the domain concepts:

- **Entities (JPA `@Entity`):** `Hotel`, `Room`, `Booking`, `Payment`, `Review`, `User`, `PriceRule`, `Coupon`, `BookingEvent`, `Notification`
- **Value object:** `NightlyRate` (`@Embeddable`, the price of one night stored inside a booking); also `service/Quote` (a `record` with a price calculation)
- **Enums:** `BookingStatus`, `CancellationPolicy`, `RoomKind`, `Role`, `PaymentMethod`, `PaymentStatus`, `PriceRule.Kind`

There is no separate class for guest, owner, room type, cancellation, refund or invoice (see section 3).

## 2. Behaviour or only data?

Most classes are data with getters and setters. The rules live in the `service/` classes, and some in the controllers in `web/`.

| Class | Behaviour in the class | Where the real logic lives |
|---|---|---|
| `Booking` | Only read-only checks: `getNights()`, `isPaid()`, `isCancellable()`, `isEditable()`, `isReviewable()` … It never changes itself — about 50 public setters, including `setStatus()`. | `BookingService`: `request()`, `move()`, `confirm()`, `cancel()`, `changeDates()` |
| `BookingStatus` (enum) | Real behaviour: the state machine `allowedNext()`, `canMoveTo()`, `blocksAvailability()` | Enforced only in `BookingService.move()`; `Booking.setStatus()` can bypass it |
| `Room` | Data only (`getDisplayName()`) — it does **not** know if it is free or what it costs | `AvailabilityService.isFree()`, `PricingService.priceOfNight()` |
| `Hotel` | Data only (`getLocation()`, `getActiveRooms()`); stores tax, cleaning fee, weekend surcharge, cancellation policy | `PricingService.quote()`, `BookingService.cancel()` |
| `PriceRule` | Some: `covers(date)`, `apply(base)` | Chosen and combined in `PricingService.priceOfNight()` |
| `CancellationPolicy` (enum) | Some: `refundPercent(days)` | Who gets how much back is decided in `BookingService.cancel()` |
| `Coupon` | Some: `isUsable(hotel)`, `isExpired()` | Counting redemptions in `BookingService.redeemCoupon()` |
| `Payment` | Data only (`getDisplaySource()`) | `PaymentService.payByCard()`, `payByPaypal()`, `refund()`, `luhnValid()` |
| `Review` | Data only (`getAverageDetail()`) | Created with setters in `web/GuestBookingController` (POST `/my/bookings/{reference}/review`) |
| `User`, `BookingEvent`, `Notification` | Data only | `UserService`, `BookingService`, `NotificationService` |

So the entities are mostly "knowing"; the "doing" sits in services and controllers. Any class that can reach a repository can change a booking through its setters without going through the rules.

## 3. Its domain model as it actually is

Sketch taken from the JPA annotations (`@ManyToOne`, `@OneToMany`, `@OneToOne`, `@ManyToMany`):

```mermaid
classDiagram
    User "1" -- "0..*" Hotel : owner
    User "0..*" -- "0..*" Hotel : favourites
    Hotel "1" -- "0..*" Room
    Room "1" -- "0..*" PriceRule
    User "1" -- "0..*" Booking : guest
    Room "1" -- "0..*" Booking
    Hotel "1" -- "0..*" Booking
    Booking "1" *-- "0..*" NightlyRate
    Booking "1" -- "0..*" Payment
    Booking "1" -- "0..*" BookingEvent
    Booking "1" -- "0..1" Review
    Review "0..*" -- "1" Hotel
    Review "0..*" -- "1" User : author
    Coupon "0..*" -- "0..1" Hotel
    Coupon "0..*" -- "0..1" User : owner
    Notification "0..*" -- "1" User : recipient
    class User { role : Role }
    class Hotel { cancellationPolicy : CancellationPolicy }
    class Room { kind : RoomKind; basePrice; capacity }
    class Booking { status : BookingStatus; cancelledBy; refundedAmount }
```

**Compared with our domain model** (`docs/design/domain-model.md`):

- **Missing in the app:** `Guest`, `Owner`, `CustomerSupport` are one class `User` with a `Role` enum. No `RoomType` — only the label enum `RoomKind`; capacity and base price sit on each `Room`. No `Cancellation` — `cancelledAt`, `cancellationReason`, `cancelledBy` are fields of `Booking`. No `Refund` — only `refundedAmount` fields on `Booking` and `Payment`. No `Invoice` — `templates/guest/invoice.html` is built from the booking's fields, without an invoice number.
- **Different:** prices are `Room.basePrice` + `PriceRule` per room + `Hotel.weekendSurchargePercent`; ours puts rates (`Price/Rate`, valid from/to) on the room type. Cancellation follows a per-hotel `CancellationPolicy` (FLEXIBLE/MODERATE/STRICT), not our 48-hour rule (D-01) or the owner's 14-day rule (D-04). A booking starts as `REQUESTED` and the owner must confirm it — our D-06 removed owner approval. A review belongs to one `Booking` (1 — 0..1); ours links it to `Guest` and `Hotel`. There is no way to remove a review (`web/AdminController` only shows an overview), against D-12.
- **Extra in the app:** `Coupon`, `Notification`, `BookingEvent`, favourites, check-in/check-out stages. `Booking` points to both `Room` and `Hotel`, although the room already knows its hotel — the two can disagree.
- **Same idea:** `NightlyRate` keeps the price that was paid per night, like our "booked price per night" (D-09).

## 4. Where would "no double booking" live?

**In the reference app** the rule is spread over three layers:

1. **The rule itself:** two JPQL queries in `repo/BookingRepository` — `findOverlapping()` and `findOverlappingExcluding()` (`checkIn < :checkOut and checkOut > :checkIn`, for statuses that block a room).
2. **Which statuses block:** `BookingStatus.blocksAvailability()`, collected into `AvailabilityService.BLOCKING`.
3. **The check:** `AvailabilityService.isFree()` / `isFreeIgnoring()`.

It is enforced in **2 places**: `BookingService.request()` (new booking) and `BookingService.changeDates()` (moving a booking). `SearchController`, `GuestBookingController` (GET `/book/{roomId}`) and `OwnerController.deleteRoom()` call the same queries again, but only to show or block other actions.

Weaknesses:
- Every new way of creating or moving a booking needs a third check, and nothing forces it. `config/DemoDataSeeder.make()` already creates bookings with setters and `bookings.save()` without any check.
- `Booking` has public `setRoom()`, `setCheckIn()`, `setCheckOut()`, `setStatus()`, so any code can create an overlap.
- No database constraint or lock: two guests who book at the same moment can both pass `isFree()` before either booking is saved.
- `test/.../BookingRulesTest` has no test for overlapping bookings.

**In our design:** the domain model gives this invariant to `Room` (invariants table, D-07), and our sequence diagram asks `:Room` with `isFree(arrival, departure)` and `reserve(dates)`. So there is one place that owns the rule.
In our class diagram (docs/design/class-diagram.png) the rule lives in one class, Room: isFree(arrival, departure) : boolean checks for overlapping bookings, and hold(dates) : boolean only succeeds if the room is free. Booking does not check it itself; it calls Room.reserve(dates). So there is one place that owns the rule, compared with two separate checks in the reference app.
