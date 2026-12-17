package de.haw.hamburg.sel.ex_observer;

/**
 * Observer pattern - CONCRETE OBSERVER 2.
 * Implements OwnerNotifier «ConcreteObserver» from our class diagram (ADR-001).
 * Informs the owner only when a guest cancels (UC-02 step 6); ignores other events.
 */
public class OwnerNotifier implements BookingObserver {
    @Override
    public void update(Booking booking, String event) {
        if (event.equals("CANCELLED_BY_GUEST")) {
            System.out.println("[Email to owner " + booking.getOwnerEmail() + "] Guest "
                    + booking.getGuestName() + " cancelled the booking for room " + booking.getRoomNumber() + ".");
        }
    }
}