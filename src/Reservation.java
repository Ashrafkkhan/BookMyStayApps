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
        System.out.println(type + " | Beds: " + beds + " | Price: " + price);
    }
}

class DoubleRoom extends Room {
    public DoubleRoom() {
        super("Double Room", 2, 90.0);
    }

    public void displayDetails() {
        System.out.println(type + " | Beds: " + beds + " | Price:  " + price);
    }
}

class SuiteRoom extends Room {
    public SuiteRoom() {
        super("Suite Room", 3, 150.0);
    }

    public void displayDetails() {
        System.out.println(type + " | Beds: " + beds + " | Price:  " + price);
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

    public void decreaseAvailability(String roomType) {
        inventory.put(roomType, inventory.get(roomType) - 1);
    }

    public void displayInventory() {
        for (String type : inventory.keySet()) {
            System.out.println(type + " Available: " + inventory.get(type));
        }
    }
}

class BookingRequest {
    String guestName;
    String roomType;

    public BookingRequest(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }
}

class BookingQueue {
    private Queue<BookingRequest> queue;

    public BookingQueue() {
        queue = new LinkedList<>();
    }

    public void addRequest(BookingRequest request) {
        queue.offer(request);
    }

    public BookingRequest getNextRequest() {
        return queue.poll();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}

class BookingService {
    private RoomInventory inventory;
    private Set<String> allocatedRoomIds;
    private HashMap<String, Set<String>> roomAllocations;
    private HashMap<String, String> guestReservation;

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        allocatedRoomIds = new HashSet<>();
        roomAllocations = new HashMap<>();
        guestReservation = new HashMap<>();
    }

    public void processBookings(BookingQueue queue) {
        int roomCounter = 1;

        while (!queue.isEmpty()) {
            BookingRequest request = queue.getNextRequest();

            if (inventory.getAvailability(request.roomType) > 0) {
                String roomId;

                do {
                    roomId = request.roomType.replace(" ", "") + "-" + roomCounter++;
                } while (allocatedRoomIds.contains(roomId));

                allocatedRoomIds.add(roomId);

                roomAllocations
                        .computeIfAbsent(request.roomType, k -> new HashSet<>())
                        .add(roomId);

                guestReservation.put(request.guestName, roomId);

                inventory.decreaseAvailability(request.roomType);

                System.out.println("Reservation Confirmed for "
                        + request.guestName + " | Room ID: " + roomId);

            } else {
                System.out.println("Reservation Failed for "
                        + request.guestName + " | No rooms available");
            }
        }
    }

    public String getReservationId(String guestName) {
        return guestReservation.get(guestName);
    }

    public void displayAllocations() {
        System.out.println("\nAllocated Rooms:");

        for (String type : roomAllocations.keySet()) {
            System.out.println(type + " -> " + roomAllocations.get(type));
        }
    }
}

class AddOnService {
    private String serviceName;
    private double cost;

    public AddOnService(String serviceName, double cost) {
        this.serviceName = serviceName;
        this.cost = cost;
    }

    public String getServiceName() {
        return serviceName;
    }

    public double getCost() {
        return cost;
    }
}

class AddOnServiceManager {
    private Map<String, List<AddOnService>> servicesByReservation;

    public AddOnServiceManager() {
        servicesByReservation = new HashMap<>();
    }

    public void addService(String reservationId, AddOnService service) {
        servicesByReservation.putIfAbsent(reservationId, new ArrayList<>());
        servicesByReservation.get(reservationId).add(service);
    }

    public double calculateTotalServiceCost(String reservationId) {
        double total = 0;
        List<AddOnService> services = servicesByReservation.get(reservationId);

        if (services != null) {
            for (AddOnService s : services) {
                total += s.getCost();
            }
        }

        return total;
    }

    public void displayServices(String reservationId) {
        List<AddOnService> services = servicesByReservation.get(reservationId);

        if (services != null) {
            for (AddOnService s : services) {
                System.out.println(s.getServiceName() + " -  " + s.getCost());
            }
        }
    }
}

public class Reservation {

    public static void main(String[] args) {

        System.out.println("=== Book My Stay App ===\n");

        RoomInventory inventory = new RoomInventory();
        BookingQueue queue = new BookingQueue();

        queue.addRequest(new BookingRequest("Ash", "Single Room"));
        queue.addRequest(new BookingRequest("Sam", "Suite Room"));
        queue.addRequest(new BookingRequest("Yagyawalk", "Double Room"));
        queue.addRequest(new BookingRequest("Hola", "Suite Room"));

        BookingService bookingService = new BookingService(inventory);
        bookingService.processBookings(queue);
        bookingService.displayAllocations();

        AddOnServiceManager serviceManager = new AddOnServiceManager();

        String reservationId = bookingService.getReservationId("Ash");

        AddOnService breakfast = new AddOnService("Breakfast", 15);
        AddOnService pickup = new AddOnService("Airport Pickup", 40);
        AddOnService spa = new AddOnService("Spa Access", 30);

        serviceManager.addService(reservationId, breakfast);
        serviceManager.addService(reservationId, pickup);
        serviceManager.addService(reservationId, spa);

        System.out.println("\nServices for Reservation " + reservationId);
        serviceManager.displayServices(reservationId);

        double totalCost = serviceManager.calculateTotalServiceCost(reservationId);
        System.out.println("Total Add-On Cost:  " + totalCost);

        System.out.println("\nRemaining Inventory:");
        inventory.displayInventory();
    }
}