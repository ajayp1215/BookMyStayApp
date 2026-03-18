import java.util.*;

// Room Domain Model
class Room {
    private String type;
    private double price;
    private List<String> amenities;

    public Room(String type, double price, List<String> amenities) {
        this.type = type;
        this.price = price;
        this.amenities = amenities;
    }

    public String getType() {
        return type;
    }

    public double getPrice() {
        return price;
    }

    public List<String> getAmenities() {
        return amenities;
    }
}

// Inventory (State Holder)
class Inventory {
    private Map<String, Integer> roomAvailability = new HashMap<>();

    public void addRoom(String roomType, int count) {
        roomAvailability.put(roomType, count);
    }

    // Read-only access
    public int getAvailability(String roomType) {
        return roomAvailability.getOrDefault(roomType, 0);
    }

    public Set<String> getAllRoomTypes() {
        return roomAvailability.keySet();
    }
}

// Search Service (Read-Only Logic)
class SearchService {
    private Inventory inventory;
    private Map<String, Room> roomData;

    public SearchService(Inventory inventory, Map<String, Room> roomData) {
        this.inventory = inventory;
        this.roomData = roomData;
    }

    public void searchAvailableRooms() {
        System.out.println("\nAvailable Rooms:\n");

        for (String type : inventory.getAllRoomTypes()) {
            int available = inventory.getAvailability(type);

            // Validation: only show available rooms
            if (available > 0) {
                Room room = roomData.get(type);

                // Defensive check
                if (room != null) {
                    System.out.println("Room Type: " + room.getType());
                    System.out.println("Price: ₹" + room.getPrice());
                    System.out.println("Amenities: " + room.getAmenities());
                    System.out.println("Available: " + available);
                    System.out.println("-----------------------------");
                }
            }
        }
    }
}

// Main Class
public class UseCase4RoomSearch {
    public static void main(String[] args) {

        // Step 1: Setup Inventory
        Inventory inventory = new Inventory();
        inventory.addRoom("Single", 3);
        inventory.addRoom("Double", 0); // Unavailable
        inventory.addRoom("Suite", 2);

        // Step 2: Setup Room Data
        Map<String, Room> roomData = new HashMap<>();
        roomData.put("Single", new Room("Single", 2000,
                Arrays.asList("WiFi", "TV")));
        roomData.put("Double", new Room("Double", 3500,
                Arrays.asList("WiFi", "TV", "AC")));
        roomData.put("Suite", new Room("Suite", 5000,
                Arrays.asList("WiFi", "TV", "AC", "Mini Bar")));

        // Step 3: Search Service
        SearchService searchService = new SearchService(inventory, roomData);

        // Step 4: Perform Search (Read-only)
        searchService.searchAvailableRooms();
    }
}