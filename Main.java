import java.util.ArrayList;
import java.util.Scanner;

// ============ الواجهة ============
interface Rentable {
    void rent();
    void returnVehicle();
    boolean isAvailable();
}

// ============ الكلاس المجرد ============
abstract class Vehicle implements Rentable {
    public static final double TAX = 0.14;

    private String id;
    private String brand;
    private boolean available;

    public Vehicle() {
        id = "V000";
        brand = "Unknown";
        available = true;
    }

    public Vehicle(String id, String brand) {
        this.id = id;
        this.brand = brand;
        this.available = true;
    }

    public String getId() { return id; }
    public String getBrand() { return brand; }
    public boolean isAvailable() { return available; }

    public void setId(String id) {
        if (id != null && !id.equals("")) this.id = id;
    }

    public void setBrand(String brand) {
        if (brand != null && !brand.equals("")) this.brand = brand;
    }

    public void rent() { available = false; }
    public void returnVehicle() { available = true; }

    public abstract double calculateRentalCost(int days);
    public abstract String getType();

    public String toString() {
        return "[" + id + "] " + brand + " (" + getType() + ")";
    }
}

// ============ Car ============
class Car extends Vehicle {
    public static final double RATE = 40;

    public Car() { super(); }
    public Car(String id, String brand) { super(id, brand); }

    public double calculateRentalCost(int days) {
        return days * RATE;
    }

    public String getType() { return "Car"; }
}

// ============ SUV ============
class SUV extends Car {
    public static final double RATE = 60;

    public SUV() { super(); }
    public SUV(String id, String brand) { super(id, brand); }

    public double calculateRentalCost(int days) {
        return days * RATE;
    }

    public String getType() { return "SUV"; }
}

// ============ Motorcycle ============
class Motorcycle extends Vehicle {
    public static final double RATE = 25;

    public Motorcycle() { super(); }
    public Motorcycle(String id, String brand) { super(id, brand); }

    public double calculateRentalCost(int days) {
        return days * RATE;
    }

    public String getType() { return "Motorcycle"; }
}

// ============ Truck ============
class Truck extends Vehicle {
    public static final double RATE = 90;

    public Truck() { super(); }
    public Truck(String id, String brand) { super(id, brand); }

    public double calculateRentalCost(int days) {
        return (days * RATE) + 50;
    }

    public String getType() { return "Truck"; }
}

// ============ Customer ============
class Customer {
    private String id;
    private String name;

    public Customer() {
        id = "C000";
        name = "Unknown";
    }

    public Customer(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public void setId(String id) {
        if (id != null && !id.equals("")) this.id = id;
    }

    public void setName(String name) {
        if (name != null && !name.equals("")) this.name = name;
    }

    public String toString() {
        return "Customer[" + id + "] " + name;
    }
}

// ============ Rental ============
class Rental {
    private Customer customer;
    private Vehicle vehicle;
    private int days;
    private boolean active;

    public Rental() {
        days = 1;
        active = true;
    }

    public Rental(Customer customer, Vehicle vehicle, int days) {
        this.customer = customer;
        this.vehicle = vehicle;
        this.days = days;
        this.active = true;
    }

    public Customer getCustomer() { return customer; }
    public Vehicle getVehicle() { return vehicle; }
    public int getDays() { return days; }
    public boolean isActive() { return active; }

    public void close() {
        active = false;
        vehicle.returnVehicle();
    }

    // Overloading
    public double calculateCost() {
        return calculateCost(days);
    }

    public double calculateCost(int d) {
        double base = vehicle.calculateRentalCost(d);
        return base + (base * Vehicle.TAX);
    }

    public String toString() {
        String status = "ACTIVE";
        if (!active) status = "RETURNED";

        return customer.getName() + " | " + vehicle.getId()
                + " | " + days + " days | Total: " + calculateCost()
                + " | " + status;
    }
}

// ============ Agency ============
class Agency {
    private Vehicle[] vehicles = new Vehicle[50];
    private int vehicleCount = 0;
    private ArrayList<Customer> customers = new ArrayList<Customer>();
    private ArrayList<Rental> rentals = new ArrayList<Rental>();

    // ---- مركبات ----
    public void addVehicle(Vehicle v) {
        if (vehicleCount < vehicles.length) {
            vehicles[vehicleCount] = v;
            vehicleCount++;
            System.out.println("Vehicle added: " + v);
        }
    }

    public Vehicle findVehicle(String id) {
        for (int i = 0; i < vehicleCount; i++) {
            if (vehicles[i].getId().equals(id)) return vehicles[i];
        }
        return null;
    }

    public void showVehicles() {
        System.out.println("---- Vehicles ----");
        for (int i = 0; i < vehicleCount; i++) {
            System.out.println(vehicles[i]);
        }
    }

    // ---- عملاء ----
    public void addCustomer(Customer c) {
        customers.add(c);
        System.out.println("Customer added: " + c);
    }

    public Customer findCustomer(String id) {
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getId().equals(id)) return customers.get(i);
        }
        return null;
    }

    // ---- إيجار ----
    public void rentVehicle(String cid, String vid, int days) {
        Customer c = findCustomer(cid);
        Vehicle v = findVehicle(vid);

        if (c == null || v == null) {
            System.out.println("!! Customer or vehicle not found.");
            return;
        }
        if (!v.isAvailable()) {
            System.out.println("!! Vehicle not available.");
            return;
        }
        if (activeCount(cid) >= 2) {
            System.out.println("!! This customer already has 2 rentals.");
            return;
        }
        if (days <= 0) {
            System.out.println("!! Days must be positive.");
            return;
        }

        v.rent();
        Rental r = new Rental(c, v, days);
        rentals.add(r);
        System.out.println("Rental created: " + r);
    }

    public void returnVehicle(String vid) {
        for (int i = 0; i < rentals.size(); i++) {
            Rental r = rentals.get(i);
            if (r.isActive() && r.getVehicle().getId().equals(vid)) {
                r.close();
                System.out.println("Vehicle returned.");
                return;
            }
        }
        System.out.println("!! No active rental for this vehicle.");
    }

    public int activeCount(String customerId) {
        int count = 0;
        for (int i = 0; i < rentals.size(); i++) {
            Rental r = rentals.get(i);
            if (r.isActive() && r.getCustomer().getId().equals(customerId)) {
                count++;
            }
        }
        return count;
    }

    public void showHistory(String cid) {
        Customer c = findCustomer(cid);
        if (c == null) {
            System.out.println("!! Customer not found.");
            return;
        }
        System.out.println("---- History of " + c.getName() + " ----");
        for (int i = 0; i < rentals.size(); i++) {
            Rental r = rentals.get(i);
            if (r.getCustomer().getId().equals(cid)) {
                System.out.println(r);
            }
        }
    }

    public double totalRevenue() {
        double sum = 0;
        for (int i = 0; i < rentals.size(); i++) {
            if (!rentals.get(i).isActive()) {
                sum = sum + rentals.get(i).calculateCost();
            }
        }
        return sum;
    }

    public void priceList(int days) {
        System.out.println("---- Prices for " + days + " days ----");
        for (int i = 0; i < vehicleCount; i++) {
            System.out.println(vehicles[i].getId() + " -> "
                    + vehicles[i].calculateRentalCost(days));
        }
    }
}

// ============ Main ============
public class Main {
    static Scanner input = new Scanner(System.in);
    static Agency agency = new Agency();

    public static void main(String[] args) {

        // بيانات جاهزة
        Car c1 = new Car("V101", "Toyota");
        SUV s1 = new SUV("V102", "Jeep");
        Motorcycle m1 = new Motorcycle("V103", "Honda");
        Truck t1 = new Truck("V104", "Volvo");

        agency.addVehicle(c1);
        agency.addVehicle(s1);
        agency.addVehicle(m1);
        agency.addVehicle(t1);

        Customer cu1 = new Customer("C201", "Ali");
        Customer cu2 = new Customer("C202", "Sara");

        agency.addCustomer(cu1);
        agency.addCustomer(cu2);

        int choice = -1;
        while (choice != 0) {
            System.out.println();
            System.out.println("===== Car Rental =====");
            System.out.println("1. Add vehicle");
            System.out.println("2. Add customer");
            System.out.println("3. Rent");
            System.out.println("4. Return");
            System.out.println("5. Show vehicles");
            System.out.println("6. Search vehicle");
            System.out.println("7. Customer history");
            System.out.println("8. Total revenue");
            System.out.println("9. Price list");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            choice = input.nextInt();
            input.nextLine();

            if (choice == 1) {
                System.out.print("Type (1=Car 2=SUV 3=Moto 4=Truck): ");
                int t = input.nextInt();
                input.nextLine();
                System.out.print("ID: ");
                String id = input.nextLine();
                System.out.print("Brand: ");
                String b = input.nextLine();

                if (t == 1) {
                    Car c = new Car(id, b);
                    agency.addVehicle(c);
                } else if (t == 2) {
                    SUV s = new SUV(id, b);
                    agency.addVehicle(s);
                } else if (t == 3) {
                    Motorcycle m = new Motorcycle(id, b);
                    agency.addVehicle(m);
                } else if (t == 4) {
                    Truck tr = new Truck(id, b);
                    agency.addVehicle(tr);
                } else {
                    System.out.println("!! Invalid type.");
                }

            } else if (choice == 2) {
                System.out.print("Customer ID: ");
                String id = input.nextLine();
                System.out.print("Name: ");
                String n = input.nextLine();
                Customer c = new Customer(id, n);
                agency.addCustomer(c);

            } else if (choice == 3) {
                System.out.print("Customer ID: ");
                String cid = input.nextLine();
                System.out.print("Vehicle ID: ");
                String vid = input.nextLine();
                System.out.print("Days: ");
                int d = input.nextInt();
                input.nextLine();
                agency.rentVehicle(cid, vid, d);

            } else if (choice == 4) {
                System.out.print("Vehicle ID: ");
                String vid = input.nextLine();
                agency.returnVehicle(vid);

            } else if (choice == 5) {
                agency.showVehicles();

            } else if (choice == 6) {
                System.out.print("Vehicle ID: ");
                String id = input.nextLine();
                Vehicle v = agency.findVehicle(id);
                if (v == null) System.out.println("!! Not found.");
                else System.out.println(v);

            } else if (choice == 7) {
                System.out.print("Customer ID: ");
                String cid = input.nextLine();
                agency.showHistory(cid);

            } else if (choice == 8) {
                System.out.println("Total revenue: " + agency.totalRevenue());

            } else if (choice == 9) {
                System.out.print("Days: ");
                int d = input.nextInt();
                input.nextLine();
                agency.priceList(d);

            } else if (choice == 0) {
                System.out.println("Goodbye!");
            } else {
                System.out.println("!! Invalid choice.");
            }
        }
    }
}