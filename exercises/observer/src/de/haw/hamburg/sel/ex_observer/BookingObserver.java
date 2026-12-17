package de.haw.hamburg.sel.ex_observer;

/**
 * Observer pattern - OBSERVER (interface).
 * Everyone who must react when a booking changes implements this interface.
 * Implements BookingObserver «Observer» from our class diagram (ADR-001).
 */
public interface BookingObserver {
    /**
     * Called by the subject (Booking) after its state has changed.
     * @param booking the booking that changed
     * @param event   what happened: CONFIRMED, CHANGED,
     *                CANCELLED_BY_GUEST or CANCELLED_BY_OWNER
     */
    void update(Booking booking, String event);
}
