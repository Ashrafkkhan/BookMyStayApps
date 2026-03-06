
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
}

class SingleRoom extends Room {
    public SingleRoom() {
        super("Single Room", 1, 50.0);
    }

    @Override
    public void displayDetails() {
        System.out.println(type + " | Beds: " + beds + " | Price: $" + price);
    }
}

class DoubleRoom extends Room {
    public DoubleRoom() {
        super("Double Room", 2, 90.0);
    }

    @Override
    public void displayDetails() {
        System.out.println(type + " | Beds: " + beds + " | Price: $" + price);
    }
}

class SuiteRoom extends Room {
    public SuiteRoom() {
        super("Suite Room", 3, 150.0);
    }

    @Override
    public void displayDetails() {
        System.out.println(type + " | Beds: " + beds + " | Price: $" + price);
    }
}

public class Reservation {
    static int singleRoomsAvailable = 5;
    static int doubleRoomsAvailable = 3;
    static int suiteRoomsAvailable = 2;

    public static void main(String[] args) {
        System.out.println("=== Book My Stay App: Use Case 2 ===\n");

        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();

        single.displayDetails();
        System.out.println("Available: " + singleRoomsAvailable + "\n");

        doubleRoom.displayDetails();
        System.out.println("Available: " + doubleRoomsAvailable + "\n");

        suite.displayDetails();
        System.out.println("Available: " + suiteRoomsAvailable + "\n");

        System.out.println("Application execution complete. Exiting.");
    }
}