import java.util.*;

abstract class Room {

    protected String type;
    protected int beds;
    protected double price;

    public Room(String type, int beds, double price) {
        this.type = type;
        this.beds = beds;
        this.price = price;
    }

    public abstract void displayDetails();

    public String getType() {
        return type;
    }
}

class SingleRoom extends Room {

    public SingleRoom() {
        super("Single Room", 1, 50.0);
    }

    public void displayDetails() {
        System.out.println(type + " | Beds: " + beds + " | Price: $" + price);
    }
}

class DoubleRoom extends Room {

    public DoubleRoom() {
        super("Double Room", 2, 90.0);
    }

    public void displayDetails() {
        System.out.println(type + " | Beds: " + beds + " | Price: $" + price);
    }
}

class SuiteRoom extends Room {

    public SuiteRoom() {
        super("Suite Room", 3, 150.0);
    }

    public void displayDetails() {
        System.out.println(type + " | Beds: " + beds + " | Price: $" + price);
    }
}

class RoomInventory {

    private HashMap<String, Integer> inventory;

    public RoomInventory() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 5);
        inventory.put("Double Room", 3);
        inventory.put("Suite Room", 2);
    }

    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }
}

class BookingRequest {

    String guestName;
    String roomType;

    public BookingRequest(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public void displayRequest() {
        System.out.println("Guest: " + guestName + " requested " + roomType);
    }
}

class BookingQueue {

    private Queue<BookingRequest> requestQueue;

    public BookingQueue() {
        requestQueue = new LinkedList<>();
    }

    public void addRequest(BookingRequest request) {
        requestQueue.offer(request);
        System.out.println("Request added to queue.");
    }

    public void displayQueue() {

        System.out.println("\nCurrent Booking Queue:");

        for (BookingRequest r : requestQueue) {
            r.displayRequest();
        }
    }
}

public class Reservation {

    public static void main(String[] args) {

        System.out.println("=== Book My Stay App: Use Case 5 ===\n");

        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();

        single.displayDetails();
        doubleRoom.displayDetails();
        suite.displayDetails();

        RoomInventory inventory = new RoomInventory();

        BookingQueue queue = new BookingQueue();

        BookingRequest r1 = new BookingRequest("Alice", "Single Room");
        BookingRequest r2 = new BookingRequest("Bob", "Suite Room");
        BookingRequest r3 = new BookingRequest("Charlie", "Double Room");

        queue.addRequest(r1);
        queue.addRequest(r2);
        queue.addRequest(r3);

        queue.displayQueue();

        System.out.println("\nRequests stored in FIFO order. No inventory updated.");
    }
}