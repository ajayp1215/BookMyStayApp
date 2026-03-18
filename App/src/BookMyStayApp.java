import java.util.*;

// Reservation Entity
class Reservation {
    private String reservationId;
    private String guestName;
    private String roomType;
    private String roomId;
    private boolean isActive;

    public Reservation(String reservationId, String guestName, String roomType, String roomId) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomId = roomId;
        this.isActive = true;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public String getRoomId() {
        return roomId;
    }

    public boolean isActive() {
        return isActive;
    }

    public void cancel() {
        isActive = false;
    }
}

// Inventory Service
class InventoryService {
    private Map<String, Integer> availability = new HashMap<>();

    public void addRoom(String type, int count) {
        availability.put(type, count);
    }

    public void increment(String type) {
        availability.put(type, availability.getOrDefault(type, 0) + 1);
    }

    public void displayInventory() {
        System.out.println("\nCurrent Inventory:");
        for (String type : availability.keySet()) {
            System.out.println(type + " -> " + availability.get(type));
        }
    }
}

// Booking History
class BookingHistory {
    private Map<String, Reservation> reservations = new HashMap<>();

    public void addReservation(Reservation r) {
        reservations.put(r.getReservationId(), r);
    }

    public Reservation getReservation(String id) {
        return reservations.get(id);
    }
}

// Cancellation Service (Rollback Logic)
class CancellationService {

    private InventoryService inventory;
    private BookingHistory history;

    // Stack to track released room IDs (LIFO)
    private Stack<String> rollbackStack = new Stack<>();

    public CancellationService(InventoryService inventory, BookingHistory history) {
        this.inventory = inventory;
        this.history = history;
    }

    public void cancelBooking(String reservationId) {

        System.out.println("\nProcessing cancellation for: " + reservationId);

        // Step 1: Validate existence
        Reservation reservation = history.getReservation(reservationId);

        if (reservation == null) {
            System.out.println("Cancellation failed: Reservation does not exist.");
            return;
        }

        // Step 2: Check if already cancelled
        if (!reservation.isActive()) {
            System.out.println("Cancellation failed: Reservation already cancelled.");
            return;
        }

        // Step 3: Push room ID to rollback stack
        rollbackStack.push(reservation.getRoomId());

        // Step 4: Restore inventory
        inventory.increment(reservation.getRoomType());

        // Step 5: Mark as cancelled
        reservation.cancel();

        // Step 6: Confirmation
        System.out.println("Cancellation successful for " + reservationId);
        System.out.println("Released Room ID: " + reservation.getRoomId());
    }

    public void showRollbackStack() {
        System.out.println("\nRollback Stack (Recent Releases): " + rollbackStack);
    }
}

// Main Class
public class UseCase10BookingCancellation {

    public static void main(String[] args) {

        // Step 1: Setup Inventory
        InventoryService inventory = new InventoryService();
        inventory.addRoom("Single", 0);
        inventory.addRoom("Suite", 0);

        // Step 2: Booking History (Assume confirmed bookings)
        BookingHistory history = new BookingHistory();

        history.addReservation(new Reservation("R101", "Alice", "Single", "S101"));
        history.addReservation(new Reservation("R102", "Bob", "Suite", "SU201"));

        // Step 3: Cancellation Service
        CancellationService cancelService = new CancellationService(inventory, history);

        // Step 4: Perform cancellations
        cancelService.cancelBooking("R101"); // valid
        cancelService.cancelBooking("R101"); // duplicate
        cancelService.cancelBooking("R999"); // invalid

        // Step 5: View rollback stack
        cancelService.showRollbackStack();

        // Step 6: Check inventory restored
        inventory.displayInventory();
    }
}