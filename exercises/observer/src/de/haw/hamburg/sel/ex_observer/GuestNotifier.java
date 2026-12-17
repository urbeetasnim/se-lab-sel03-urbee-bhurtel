package de.haw.hamburg.sel.ex_observer;

/**
 * Observer pattern - CONCRETE OBSERVER 1.
 * Implements GuestNotifier «ConcreteObserver» from our class diagram (ADR-001).
 * Informs the guest about every change of their booking.
 */
public class GuestNotifier implements BookingObserver {
    @Override
    public void update(Booking booking, String event) {
        String text;
        switch (event) {
            case "CONFIRMED":          text = "Your booking for room " + booking.getRoomNumber() + " is confirmed. Receipt attached."; break;
            case "CHANGED":            text = "Your booking has been changed."; break;
            case "CANCELLED_BY_GUEST": text = "Your cancellation is confirmed."; break;
            case "CANCELLED_BY_OWNER": text = "The hotel has cancelled your booking. You get a full refund."; break;
            default: return;
        }
        System.out.println("[Email to guest " + booking.getGuestEmail() + "] " + text);
    }
}
