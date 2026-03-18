import java.util.*;

// Custom Exception for Invalid Booking
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

// Reservation Entity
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
}

// Inventory Service with Validation
class InventoryService {
    private Map<String, Integer> availability = new HashMap<>();

    public void addRoom(String type, int count) {
        availability.put(type, count);
    }

    public int getAvailability(String type) {
        return availability.getOrDefault(type, -1);
    }

    public boolean isValidRoomType(String type) {
        return availability.containsKey(type);
    }

    public void decrement(String type) throws InvalidBookingException {
        int current = getAvailability(type);

        if (current <= 0) {
            throw new InvalidBookingException("No available rooms for type: " + type);
        }

        availability.put(type, current - 1);
    }
}

// Validator (Fail-Fast Checks)
class BookingValidator {

    public static void validate(Reservation reservation, InventoryService inventory)
            throws InvalidBookingException {

        if (reservation.getGuestName() == null || reservation.getGuestName().isEmpty()) {
            throw new InvalidBookingException("Guest name cannot be empty.");
        }

        if (reservation.getRoomType() == null || reservation.getRoomType().isEmpty()) {
            throw new InvalidBookingException("Room type cannot be empty.");
        }

        if (!inventory.isValidRoomType(reservation.getRoomType())) {
            throw new InvalidBookingException("Invalid room type: " + reservation.getRoomType());
        }

        if (inventory.getAvailability(reservation.getRoomType()) <= 0) {
            throw new InvalidBookingException("Room not available: " + reservation.getRoomType());
        }
    }
}

// Booking Service with Error Handling
class BookingService {

    private InventoryService inventory;

    public BookingService(InventoryService inventory) {
        this.inventory = inventory;
    }

    public void processBooking(Reservation reservation) {
        try {
            // Step 1: Validate (Fail-Fast)
            BookingValidator.validate(reservation, inventory);

            // Step 2: Allocate (safe after validation)
            inventory.decrement(reservation.getRoomType());

            // Step 3: Confirm booking
            System.out.println("Booking successful for " + reservation.getGuestName() +
                    " [" + reservation.getRoomType() + "]");

        } catch (InvalidBookingException e) {
            // Graceful failure
            System.out.println("Booking failed: " + e.getMessage());
        }
    }
}

// Main Class
public class UseCase9ErrorHandlingValidation {

    public static void main(String[] args) {

        // Step 1: Setup Inventory
        InventoryService inventory = new InventoryService();
        inventory.addRoom("Single", 1);
        inventory.addRoom("Suite", 0);

        // Step 2: Booking Service
        BookingService bookingService = new BookingService(inventory);

        // Step 3: Test Cases (Valid + Invalid)

        // Valid booking
        bookingService.processBooking(new Reservation("Alice", "Single"));

        // Invalid: No availability
        bookingService.processBooking(new Reservation("Bob", "Suite"));

        // Invalid: Wrong room type
        bookingService.processBooking(new Reservation("Charlie", "Deluxe"));

        // Invalid: Empty guest name
        bookingService.processBooking(new Reservation("", "Single"));

        // Invalid: Empty room type
        bookingService.processBooking(new Reservation("David", ""));
    }
}