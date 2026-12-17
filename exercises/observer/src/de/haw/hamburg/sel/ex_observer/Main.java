package de.haw.hamburg.sel.ex_observer;

/**
 * Demo of the Observer pattern on our hotel booking design (ADR-001).
 * Subject: Booking. Observer: BookingObserver.
 * Concrete observers: GuestNotifier, OwnerNotifier.
 * Adding a new channel (e.g. SMS) = one new class implementing BookingObserver,
 * no change to Booking.
 */
public class Main {
    public static void main(String[] args) {
        Booking booking = new Booking("Anna Schmidt", "anna@example.com", "owner@hotel-kiel.de", 12);
        booking.attach(new GuestNotifier());
        booking.attach(new OwnerNotifier());

        System.out.println("--- Guest pays, booking is confirmed ---");
        booking.confirm();

        System.out.println("\n--- Guest changes the dates ---");
        booking.change();

        System.out.println("\n--- Guest cancels ---");
        booking.cancelByGuest();

        System.out.println("\n--- Second booking, cancelled by the owner ---");
        Booking second = new Booking("Ben Weber", "ben@example.com", "owner@hotel-kiel.de", 7);
        second.attach(new GuestNotifier());
        second.attach(new OwnerNotifier());
        second.cancelByOwner();
    }
}
