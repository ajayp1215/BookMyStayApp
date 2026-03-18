import java.util.*;

// Reservation (Booking Intent)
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

// Inventory Service (State Holder)
class InventoryService {
    private Map<String, Integer> availability = new HashMap<>();

    public void addRoom(String type, int count) {
        availability.put(type, count);
    }

    public int getAvailability(String type) {
        return availability.getOrDefault(type, 0);
    }

    public void decrement(String type) {
        availability.put(type, availability.get(type) - 1);
    }

    public void displayInventory() {
        System.out.println("\nCurrent Inventory:");
        for (String type : availability.keySet()) {
            System.out.println(type + " -> " + availability.get(type));
        }
    }
}

// Booking Request Queue (FIFO)
class BookingQueue {
    private Queue<Reservation> queue = new LinkedList<>();

    public void add(Reservation r) {
        queue.offer(r);
    }

    public Reservation getNext() {
        return queue.poll(); // dequeue
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}

// Booking Service (Core Logic)
class BookingService {

    private InventoryService inventory;

    // Track all allocated room IDs (global uniqueness)
    private Set<String> allocatedRoomIds = new HashSet<>();

    // Track room type -> assigned IDs
    private Map<String, Set<String>> roomAllocations = new HashMap<>();

    public BookingService(InventoryService inventory) {
        this.inventory = inventory;
    }

    public void processBooking(Reservation reservation) {

        String type = reservation.getRoomType();

        System.out.println("\nProcessing booking for " + reservation.getGuestName());

        // Step 1: Check availability
        if (inventory.getAvailability(type) <= 0) {
            System.out.println("No rooms available for type: " + type);
            return;
        }

        // Step 2: Generate unique room ID
        String roomId;
        do {
            roomId = type.substring(0, 1).toUpperCase() + (100 + new Random().nextInt(900));
        } while (allocatedRoomIds.contains(roomId));

        // Step 3: Assign room (atomic logic)
        allocatedRoomIds.add(roomId);

        roomAllocations.putIfAbsent(type, new HashSet<>());
        roomAllocations.get(type).add(roomId);

        // Step 4: Update inventory immediately
        inventory.decrement(type);

        // Step 5: Confirm booking
        System.out.println("Booking Confirmed!");
        System.out.println("Guest: " + reservation.getGuestName());
        System.out.println("Room Type: " + type);
        System.out.println("Allocated Room ID: " + roomId);
    }

    public void displayAllocations() {
        System.out.println("\nRoom Allocations:");
        for (String type : roomAllocations.keySet()) {
            System.out.println(type + " -> " + roomAllocations.get(type));
        }
    }
}

// Main Class
public class UseCase6RoomAllocationService {

    public static void main(String[] args) {

        // Step 1: Setup Inventory
        InventoryService inventory = new InventoryService();
        inventory.addRoom("Single", 2);
        inventory.addRoom("Suite", 1);

        // Step 2: Setup Booking Queue
        BookingQueue queue = new BookingQueue();
        queue.add(new Reservation("Alice", "Single"));
        queue.add(new Reservation("Bob", "Suite"));
        queue.add(new Reservation("Charlie", "Single"));
        queue.add(new Reservation("Diana", "Suite")); // Should fail

        // Step 3: Booking Service
        BookingService bookingService = new BookingService(inventory);

        // Step 4: Process Queue (FIFO)
        while (!queue.isEmpty()) {
            Reservation r = queue.getNext();
            bookingService.processBooking(r);
        }

        // Step 5: Show Final State
        bookingService.displayAllocations();
        inventory.displayInventory();
    }
}