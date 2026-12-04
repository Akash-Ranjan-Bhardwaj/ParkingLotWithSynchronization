package Entities.service;

import Entities.*;
import Entities.calculateBillStrategy.CalculateBillStrategy;
import Entities.paymentStrategy.PaymentStrategy;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class ParkingMangerService {

    private final AtomicLong reservationCounter = new AtomicLong(1000);

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    private final String name;

    private final List<ParkingFloor> parkingFloors;

    private final Map<Integer, Ticket> tickets = new ConcurrentHashMap<>();

    private final Map<Integer, Vehicle> vehicleRegistry = new ConcurrentHashMap<>();

    // Prevents two threads from processing the same ticket simultaneously.
    private final Set<Integer> ticketsBeingProcessed = ConcurrentHashMap.newKeySet();

    private final CalculateBillStrategy calculateBillStrategy;
    private final PaymentStrategy paymentStrategy;

    public ParkingMangerService(String name, List<ParkingFloor> parkingFloors, CalculateBillStrategy calculateBillStrategy, PaymentStrategy paymentStrategy) {
        this.name = name;
        this.parkingFloors = parkingFloors;
        this.calculateBillStrategy = calculateBillStrategy;
        this.paymentStrategy = paymentStrategy;
    }

    public String getName() {
        return name;
    }

    public void registerVehicle(Vehicle vehicle) {
        vehicleRegistry.put(vehicle.getVehicleId(), vehicle);
    }

    public int park(int vehicleId) {

        // Validate vehicle registration.
        if (!vehicleRegistry.containsKey(vehicleId)) {
            throw new IllegalArgumentException("Vehicle is not registered");
        }

        // Generate unique reservation ID for this parking attempt.
        long reservationId = reservationCounter.getAndIncrement();

        ParkingSpot availableSpot = null;

        // Find and reserve a spot.
        for (ParkingFloor floor : parkingFloors) {

            for (ParkingSpot spot : floor.getParkingSpotList()) {

                if (spot.reserve(reservationId)) {
                    availableSpot = spot;
                    break;
                }
            }

            if (availableSpot != null) {
                break;
            }
        }

        if (availableSpot == null) {
            throw new IllegalStateException("No parking spot available");
        }

        ScheduledFuture<?> expiryTask = null;
        Ticket ticket = null;
        boolean ticketInserted = false;

        try {

            // Schedule reservation expiry.
            expiryTask = scheduleExpiry(availableSpot, reservationId);

            // Create ticket.
            ticket = new Ticket(availableSpot.getParkingSpotID(), vehicleId);

            // Register ticket before booking.
            // If booking fails, we'll remove it in rollback.
            Ticket existingTicket = tickets.putIfAbsent(ticket.getTicketId(), ticket);

            if (existingTicket != null) {
                throw new IllegalStateException("Duplicate ticket ID generated");
            }

            ticketInserted = true;

            // Transition RESERVED -> BOOKED.
            // Reservation ownership must match.
            if (!availableSpot.book(reservationId)) {
                throw new IllegalStateException("Reservation expired or booking failed");
            }

            // Booking succeeded. Cancel the expiry task.
            expiryTask.cancel(false);

            return ticket.getTicketId();

        } catch (RuntimeException exception) {

            // Roll back ticket registration if it was inserted.
            if (ticketInserted && ticket != null) {
                tickets.remove(ticket.getTicketId(), ticket);
            }

            // Release reservation if it still belongs to us.
            availableSpot.cancelReservation(reservationId);

            // Cancel scheduled task if present.
            if (expiryTask != null) {
                expiryTask.cancel(false);
            }

            throw exception;
        }
    }

    public boolean unPark(int ticketId) {

        // Fetch ticket directly from the map.
        Ticket ticket = tickets.get(ticketId);

        if (ticket == null) {
            throw new IllegalArgumentException("Invalid ticket ID");
        }

        // Prevent concurrent unpark attempts for the same ticket.
        if (!ticketsBeingProcessed.add(ticketId)) {
            return false;
        }

        try {

            ticket.setExitTime(LocalDateTime.now());

            // Calculate bill.
            int paymentAmount = calculateBillStrategy.calculateBill(ticket, vehicleRegistry);

            // Process payment.
            boolean paymentSuccessful = paymentStrategy.pay();

            if (!paymentSuccessful) {
                return false;
            }

            // Find associated spot.
            ParkingSpot spot = findSpotById(ticket.getSpotId());

            if (spot == null) {
                throw new IllegalStateException("Parking spot associated with ticket not found");
            }

            // Release spot only after successful payment.
            if (!spot.release()) {
                return false;
            }

            // Remove ticket after successful release.
            tickets.remove(ticketId, ticket);

            return true;

        } finally {
            ticketsBeingProcessed.remove(ticketId);
        }
    }

    private ParkingSpot findSpotById(int spotId) {

        for (ParkingFloor floor : parkingFloors) {

            for (ParkingSpot spot : floor.getParkingSpotList()) {

                if (spot.getParkingSpotID() == spotId) {
                    return spot;
                }
            }
        }

        return null;
    }

    private ScheduledFuture<?> scheduleExpiry(ParkingSpot spot, long reservationId) {

        return scheduler.schedule(() -> spot.cancelReservation(reservationId), 30, TimeUnit.SECONDS);
    }

    // Call this when the parking service is shutting down.
    public void shutdown() {
        scheduler.shutdown();
    }
}