import java.util.*;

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

// Thread-Safe Inventory Service
class InventoryService {
    private Map<String, Integer> availability = new HashMap<>();

    public InventoryService() {
        availability.put("Single", 2);
        availability.put("Suite", 1);
    }

    // Synchronized critical section
    public synchronized boolean allocateRoom(String type) {
        int available = availability.getOrDefault(type, 0);

        if (available > 0) {
            availability.put(type, available - 1);
            return true;
        }
        return false;
    }

    public synchronized void displayInventory() {
        System.out.println("\nFinal Inventory:");
        for (String type : availability.keySet()) {
            System.out.println(type + " -> " + availability.get(type));
        }
    }
}

// Thread-Safe Booking Queue
class BookingQueue {
    private Queue<Reservation> queue = new LinkedList<>();

    public synchronized void addRequest(Reservation r) {
        queue.offer(r);
    }

    public synchronized Reservation getRequest() {
        return queue.poll();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }
}

// Booking Processor (Runnable)
class BookingProcessor implements Runnable {

    private BookingQueue queue;
    private InventoryService inventory;

    public BookingProcessor(BookingQueue queue, InventoryService inventory) {
        this.queue = queue;
        this.inventory = inventory;
    }

    @Override
    public void run() {
        while (true) {
            Reservation r;

            // Critical section: safely fetch request
            synchronized (queue) {
                if (queue.isEmpty()) {
                    break;
                }
                r = queue.getRequest();
            }

            if (r != null) {
                process(r);
            }
        }
    }

    private void process(Reservation r) {
        boolean success = inventory.allocateRoom(r.getRoomType());

        if (success) {
            System.out.println(Thread.currentThread().getName() +
                    " booked " + r.getRoomType() +
                    " for " + r.getGuestName());
        } else {
            System.out.println(Thread.currentThread().getName() +
                    " FAILED booking for " + r.getGuestName() +
                    " (No availability)");
        }
    }
}

// Main Class
public class UseCase11ConcurrentBookingSimulation {

    public static void main(String[] args) {

        // Shared resources
        BookingQueue queue = new BookingQueue();
        InventoryService inventory = new InventoryService();

        // Simulate concurrent requests
        queue.addRequest(new Reservation("Alice", "Single"));
        queue.addRequest(new Reservation("Bob", "Single"));
        queue.addRequest(new Reservation("Charlie", "Single")); // extra
        queue.addRequest(new Reservation("Diana", "Suite"));
        queue.addRequest(new Reservation("Eve", "Suite")); // extra

        // Create multiple threads
        Thread t1 = new Thread(new BookingProcessor(queue, inventory), "Thread-1");
        Thread t2 = new Thread(new BookingProcessor(queue, inventory), "Thread-2");
        Thread t3 = new Thread(new BookingProcessor(queue, inventory), "Thread-3");

        // Start threads
        t1.start();
        t2.start();
        t3.start();

        // Wait for completion
        try {
            t1.join();
            t2.join();
            t3.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Final state
        inventory.displayInventory();
    }
}