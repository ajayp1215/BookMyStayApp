import java.util.*;

// Reservation Entity (Represents booking intent)
class Reservation {
    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    @Override
    public String toString() {
        return "Guest: " + guestName + ", Room Type: " + roomType;
    }
}

// Booking Request Queue (FIFO Handling)
class BookingRequestQueue {
    private Queue<Reservation> queue;

    public BookingRequestQueue() {
        queue = new LinkedList<>();
    }

    // Add request to queue
    public void addRequest(Reservation reservation) {
        queue.offer(reservation);
        System.out.println("Booking request added: " + reservation);
    }

    // View all requests (without removing)
    public void viewRequests() {
        System.out.println("\nCurrent Booking Queue:");
        if (queue.isEmpty()) {
            System.out.println("No booking requests.");
            return;
        }

        for (Reservation r : queue) {
            System.out.println(r);
        }
    }

    // Peek next request (FIFO)
    public Reservation peekNext() {
        return queue.peek();
    }
}

// Main Class
public class UseCase5BookingRequestQueue {
    public static void main(String[] args) {

        // Step 1: Initialize Queue
        BookingRequestQueue requestQueue = new BookingRequestQueue();

        // Step 2: Simulate Incoming Booking Requests
        requestQueue.addRequest(new Reservation("Alice", "Single"));
        requestQueue.addRequest(new Reservation("Bob", "Suite"));
        requestQueue.addRequest(new Reservation("Charlie", "Double"));
        requestQueue.addRequest(new Reservation("Diana", "Suite"));

        // Step 3: View Queue (Preserves Order)
        requestQueue.viewRequests();

        // Step 4: Show Next Request (FIFO)
        Reservation next = requestQueue.peekNext();
        System.out.println("\nNext request to process:");
        if (next != null) {
            System.out.println(next);
        }
    }
}