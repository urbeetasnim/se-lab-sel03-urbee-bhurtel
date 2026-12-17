package de.haw.hamburg.sel.ex_observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Observer pattern - SUBJECT.
 * Implements Booking «Subject» from our class diagram (ADR-001).
 * Keeps a list of observers and notifies them after every state change.
 * Only the part of Booking that the pattern touches is implemented here.
 */
public class Booking {
    private final String guestName;
    private final String guestEmail;
    private final String ownerEmail;
    private final int roomNumber;
    private String status = "PENDING";
    private final List<BookingObserver> observers = new ArrayList<>();

    public Booking(String guestName, String guestEmail, String ownerEmail, int roomNumber) {
        this.guestName = guestName;
        this.guestEmail = guestEmail;
        this.ownerEmail = ownerEmail;
        this.roomNumber = roomNumber;
    }

    public void attach(BookingObserver o) { observers.add(o); }

    public void detach(BookingObserver o) { observers.remove(o); }

    /** Tells every attached observer what happened. */
    private void notifyObservers(String event) {
        for (BookingObserver o : observers) {
            o.update(this, event);
        }
    }

    // State changes - each one notifies the observers (UC-01, UC-02, UC-03)
    public void confirm() {                 // UC-01 step 6-7
        status = "CONFIRMED";
        notifyObservers("CONFIRMED");
    }

    public void change() {                  // UC-03 step 6-7
        notifyObservers("CHANGED");
    }

    public void cancelByGuest() {           // UC-02 step 4-7
        status = "CANCELLED";
        notifyObservers("CANCELLED_BY_GUEST");
    }

    public void cancelByOwner() {           // UC-02 flow C
        status = "CANCELLED";
        notifyObservers("CANCELLED_BY_OWNER");
    }

    public String getGuestName()  { return guestName; }
    public String getGuestEmail() { return guestEmail; }
    public String getOwnerEmail() { return ownerEmail; }
    public int getRoomNumber()    { return roomNumber; }
    public String getStatus()     { return status; }
}
