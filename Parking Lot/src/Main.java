import dto.Vehicle;
import entity.ParkingSpot;
import entity.Ticket;
import enums.SpotType;
import enums.VehicleType;
import services.ParkingLot;
import services.ParkingSpotManager;
import strategy.impl.FixedPricingStrategy;
import strategy.impl.RandomParkingStrategy;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {

    /**
     * Classes:
     * Vehicle -> properties: vehicleNo, vehicleType
     * ParkingLot -> properties: ParkingSpotManager, PricingStrategy ; function: allocateParkingSpace (use ParkingStrategy and
     * generate Ticket), deallocateParkingSpace (free space and compute cost)
     * ParkingSpot -> spotId, isOccupied
     * ParkingSpotManager -> properties: ParkingSpotStrategy, List[ParkingSpots], functions:
     * PricingStrategy -> hourly and fixedPrice
     * Ticket -> vehicleNo, spotId, entryTime
     * PaymentService -> function: pay()
     *
     * Enums:
     * VehicleType -> 2 wheeler, 4wheeler
     */

    public static void test1(){
        // Initialize parking spots
        Map<String, ParkingSpot> parkingSpots = new HashMap<>();

        // Create 5 spots for 2 wheelers
        for (int i = 0; i < 5; i++) {
            ParkingSpot spot = new ParkingSpot(SpotType.TWO_WHEELER);
            spot.setIsOccupied(false);
            parkingSpots.put(spot.getSpotId(), spot);
        }

        // Create 5 spots for 4 wheelers
        for (int i = 0; i < 5; i++) {
            ParkingSpot spot = new ParkingSpot(SpotType.FOUR_WHEELER);
            spot.setIsOccupied(false);
            parkingSpots.put(spot.getSpotId(), spot);
        }

        // Create 3 spots for heavy vehicles
        for (int i = 0; i < 3; i++) {
            ParkingSpot spot = new ParkingSpot(SpotType.HEAVY);
            spot.setIsOccupied(false);
            parkingSpots.put(spot.getSpotId(), spot);
        }

        // Create ParkingSpotManager with RandomParkingStrategy
        ParkingSpotManager parkingSpotManager = new ParkingSpotManager(parkingSpots, new RandomParkingStrategy());

        // Create ticket map
        Map<String, Ticket> ticketMap = new HashMap<>();

        // Create ParkingLot with Fixed Pricing Strategy
        ParkingLot parkingLot = new ParkingLot(parkingSpotManager, ticketMap, new FixedPricingStrategy());

        // Demo: Vehicle entry and exit
        try {
            System.out.println("=== Parking Lot Management System Demo ===\n");

            // Create vehicles
            Vehicle vehicle1 = new Vehicle("KA-01-AB-1234", VehicleType.FOUR_WHEELER);
            Vehicle vehicle2 = new Vehicle("KA-02-CD-5678", VehicleType.TWO_WHEELER);
            Vehicle vehicle3 = new Vehicle("KA-03-EF-9012", VehicleType.FOUR_WHEELER);

            // Vehicle 1 entry
            System.out.println("Vehicle 1 Entry: " + vehicle1.getVehicleNumber());
            Ticket ticket1 = parkingLot.handleEntry(vehicle1);
            if (ticket1 != null) {
                System.out.println("✓ Ticket issued: " + ticket1.getTicketId());
                System.out.println("  Assigned Spot: " + ticket1.getSpotId() + "\n");
            }

            // Vehicle 2 entry
            System.out.println("Vehicle 2 Entry: " + vehicle2.getVehicleNumber());
            Ticket ticket2 = parkingLot.handleEntry(vehicle2);
            if (ticket2 != null) {
                System.out.println("✓ Ticket issued: " + ticket2.getTicketId());
                System.out.println("  Assigned Spot: " + ticket2.getSpotId() + "\n");
            }

            // Vehicle 3 entry
            System.out.println("Vehicle 3 Entry: " + vehicle3.getVehicleNumber());
            Ticket ticket3 = parkingLot.handleEntry(vehicle3);
            if (ticket3 != null) {
                System.out.println("✓ Ticket issued: " + ticket3.getTicketId());
                System.out.println("  Assigned Spot: " + ticket3.getSpotId() + "\n");
            }

            // Simulate parking duration
            Thread.sleep(1000);

            // Vehicle 1 exit
            System.out.println("Vehicle 1 Exit:");
            parkingLot.handleExit(ticket1.getTicketId());
            System.out.println("✓ Spot freed\n");

            // Vehicle 2 exit
            System.out.println("Vehicle 2 Exit:");
            parkingLot.handleExit(ticket2.getTicketId());
            System.out.println("✓ Spot freed\n");

            // Vehicle 3 exit
            System.out.println("Vehicle 3 Exit:");
            parkingLot.handleExit(ticket3.getTicketId());
            System.out.println("✓ Spot freed\n");

            System.out.println("=== Demo Completed ===");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * test2: Demonstrates ExecutorService for multi-threaded parking operations
     * and shows how ReentrantLock prevents race conditions when multiple threads
     * try to allocate/deallocate parking spots simultaneously.
     */
    public static void test2() {
        System.out.println("\n\n╔════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║         TEST 2: ExecutorService & ReentrantLock Demonstration              ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════════════╝\n");

        // Initialize parking spots with limited capacity
        Map<String, ParkingSpot> parkingSpots = new HashMap<>();
        int totalSpots = 10;

        // Create parking spots
        for (int i = 0; i < totalSpots; i++) {
            ParkingSpot spot = new ParkingSpot(SpotType.FOUR_WHEELER);
            spot.setIsOccupied(false);
            parkingSpots.put(spot.getSpotId(), spot);
        }

        System.out.println("Initial Setup:");
        System.out.println("  • Total Parking Spots: " + totalSpots);
        System.out.println("  • Concurrent Vehicles: 15");
        System.out.println("  • Thread Pool Size: 5\n");

        // Create ParkingSpotManager with RandomParkingStrategy and ReentrantLock
        ParkingSpotManager parkingSpotManager = new ParkingSpotManager(parkingSpots, new RandomParkingStrategy());

        // Create ticket map
        Map<String, Ticket> ticketMap = new HashMap<>();

        // Create ParkingLot with Fixed Pricing Strategy
        ParkingLot parkingLot = new ParkingLot(parkingSpotManager, ticketMap, new FixedPricingStrategy());

        // ExecutorService with fixed thread pool of 5 threads
        ExecutorService executorService = Executors.newFixedThreadPool(5);

        // Counters for tracking operations
        AtomicInteger successfulEntries = new AtomicInteger(0);
        AtomicInteger failedEntries = new AtomicInteger(0);
        AtomicInteger successfulExits = new AtomicInteger(0);

        System.out.println("Starting concurrent vehicle operations...\n");
        System.out.println("─────────────────────────────────────────────────────────────────────────────");

        try {
            // Simulate 15 vehicles trying to enter parking lot concurrently
            Map<String, Ticket> allocatedTickets = new HashMap<>();

            for (int i = 1; i <= 15; i++) {
                final int vehicleId = i;
                final String vehicleNumber = String.format("Vehicle-%02d", vehicleId);

                executorService.execute(() -> {
                    try {
                        // Simulate some processing delay
                        Thread.sleep((long) (Math.random() * 100));

                        Vehicle vehicle = new Vehicle(vehicleNumber, VehicleType.FOUR_WHEELER);

                        System.out.println("[Thread: " + Thread.currentThread().getName() + "] " +
                                vehicleNumber + " requesting entry...");

                        // This operation is protected by ReentrantLock in ParkingSpotManager
                        Ticket ticket = parkingLot.handleEntry(vehicle);

                        if (ticket != null) {
                            synchronized (allocatedTickets) {
                                allocatedTickets.put(ticket.getTicketId(), ticket);
                            }
                            successfulEntries.incrementAndGet();
                            System.out.println("[Thread: " + Thread.currentThread().getName() + "] " +
                                    "✓ " + vehicleNumber + " parked at Spot: " + ticket.getSpotId());
                        } else {
                            failedEntries.incrementAndGet();
                            System.out.println("[Thread: " + Thread.currentThread().getName() + "] " +
                                    "✗ " + vehicleNumber + " - No parking available!");
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (Exception e) {
                        System.out.println("[Thread: " + Thread.currentThread().getName() + "] " +
                                "Error: " + e.getMessage());
                    }
                });
            }

            // Wait for all entry operations to complete
            executorService.shutdown();
            boolean completed = executorService.awaitTermination(30, TimeUnit.SECONDS);

            if (!completed) {
                System.out.println("Executor service did not terminate in time");
            }

            System.out.println("\n─────────────────────────────────────────────────────────────────────────────");
            System.out.println("\nEntry Phase Summary:");
            System.out.println("  • Successful Entries: " + successfulEntries.get());
            System.out.println("  • Failed Entries: " + failedEntries.get());
            System.out.println("  • Available Spots Remaining: " +
                    parkingSpots.values().stream().filter(spot -> !spot.getIsOccupied()).count());

            // Simulate some parking time
            System.out.println("\n[Simulating vehicles parked...]");
            Thread.sleep(2000);

            // Exit Phase: Vehicles start leaving
            System.out.println("\n─────────────────────────────────────────────────────────────────────────────");
            System.out.println("Starting exit phase...\n");

            ExecutorService exitExecutorService = Executors.newFixedThreadPool(3);

            // Create exit tasks for all parked vehicles
            allocatedTickets.forEach((ticketId, ticket) -> {
                exitExecutorService.execute(() -> {
                    try {
                        Thread.sleep((long) (Math.random() * 100));
                        System.out.println("[Thread: " + Thread.currentThread().getName() + "] " +
                                "Processing exit for Ticket: " + ticketId.substring(0, 8) + "...");

                        // This operation is also protected by ReentrantLock
                        Boolean exitSuccess = parkingLot.handleExit(ticketId);

                        if (exitSuccess) {
                            successfulExits.incrementAndGet();
                            System.out.println("[Thread: " + Thread.currentThread().getName() + "] " +
                                    "✓ Vehicle exited successfully. Spot freed.");
                        }
                    } catch (Exception e) {
                        System.out.println("[Thread: " + Thread.currentThread().getName() + "] " +
                                "Error during exit: " + e.getMessage());
                    }
                });
            });

            exitExecutorService.shutdown();
            boolean exitCompleted = exitExecutorService.awaitTermination(30, TimeUnit.SECONDS);

            System.out.println("\n─────────────────────────────────────────────────────────────────────────────");
            System.out.println("\nFinal Summary:");
            System.out.println("  • Successful Exits: " + successfulExits.get());
            System.out.println("  • Total Successful Entries: " + successfulEntries.get());
            System.out.println("  • Available Spots After All Operations: " +
                    parkingSpots.values().stream().filter(spot -> !spot.getIsOccupied()).count());

            System.out.println("\n╔════════════════════════════════════════════════════════════════════════════╗");
            System.out.println("║  ReentrantLock Analysis:                                                 ║");
            System.out.println("║  • The ReentrantLock ensures thread-safe access to parking spot allocation║");
            System.out.println("║  • While 5 threads (entry) and 3 threads (exit) operate concurrently,    ║");
            System.out.println("║    the lock prevents race conditions on the parkingSpots map.           ║");
            System.out.println("║  • Only one thread can acquire the lock at a time, ensuring data        ║");
            System.out.println("║    consistency when accessing and modifying parking spot states.        ║");
            System.out.println("║  • Fair lock mode (true) ensures threads are processed in FIFO order.   ║");
            System.out.println("╚════════════════════════════════════════════════════════════════════════════╝\n");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Test interrupted: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Run test1 by default
//        test1();

        // Uncomment below to run test2 instead (demonstrates ExecutorService and ReentrantLock)
         test2();
    }
}