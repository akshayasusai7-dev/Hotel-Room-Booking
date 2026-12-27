package com.anudip.hotel;

import com.anudip.hotel.entity.*;
import com.anudip.hotel.service.HotelService;
import com.anudip.hotel.service.HotelServiceImpl;
import com.anudip.hotel.util.HibernateUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        HotelService service = new HotelServiceImpl();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n========== HOTEL ROOM BOOKING SYSTEM ==========");
            System.out.println("1. Add Room");
            System.out.println("2. Register Guest (with ID Proof)");
            System.out.println("3. Add Amenity (WiFi, Breakfast, Spa)");
            System.out.println("4. Book a Room");
            System.out.println("5. View Available Rooms (HQL)");
            System.out.println("6. Search Rooms by Price Range (HQL)");
            System.out.println("7. View All Bookings");
            System.out.println("8. Cancel Booking");
            System.out.println("9. Total Bookings Count (HQL Aggregate)");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter Room Number (e.g., 101): ");
                    String roomNo = sc.nextLine();
                    System.out.print("Enter Room Type (AC / Non-AC / Deluxe): ");
                    String roomType = sc.nextLine();
                    System.out.print("Enter Price per Night: ");
                    double price = sc.nextDouble();
                    service.addRoom(roomNo, roomType, price);
                    break;

                case 2:
                    System.out.print("Enter Guest Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Phone Number: ");
                    String phone = sc.nextLine();
                    System.out.print("Enter ID Proof Type (Aadhaar / Passport): ");
                    String proofType = sc.nextLine();
                    System.out.print("Enter ID Proof Number: ");
                    String proofNo = sc.nextLine();
                    service.registerGuest(name, phone, proofType, proofNo);
                    break;

                case 3:
                    System.out.print("Enter Amenity Name (e.g., WiFi, Breakfast): ");
                    String amenityName = sc.nextLine();
                    System.out.print("Enter Extra Cost: ");
                    double cost = sc.nextDouble();
                    service.addAmenity(amenityName, cost);
                    break;

                case 4:
                    System.out.print("Enter Guest ID: ");
                    int guestId = sc.nextInt();
                    System.out.print("Enter Room ID: ");
                    int roomId = sc.nextInt();
                    System.out.print("Enter Number of Days: ");
                    int days = sc.nextInt();

                    List<Amenity> amenities = service.viewAllAmenities();
                    List<Integer> amenityIds = new ArrayList<>();
                    if (!amenities.isEmpty()) {
                        System.out.println("Available Amenities:");
                        for (Amenity a : amenities) {
                            System.out.println("  ID " + a.getId() + ": " + a);
                        }
                        System.out.print("How many amenities to add? (0 for none): ");
                        int count = sc.nextInt();
                        for (int i = 0; i < count; i++) {
                            System.out.print("Enter Amenity ID " + (i + 1) + ": ");
                            amenityIds.add(sc.nextInt());
                        }
                    }
                    service.bookRoom(guestId, roomId, days, amenityIds);
                    break;

                case 5:
                    List<Room> availableRooms = service.viewAvailableRooms();
                    if (availableRooms.isEmpty()) {
                        System.out.println("No available rooms found.");
                    } else {
                        availableRooms.forEach(System.out::println);
                    }
                    break;

                case 6:
                    System.out.print("Enter Minimum Price: ");
                    double min = sc.nextDouble();
                    System.out.print("Enter Maximum Price: ");
                    double max = sc.nextDouble();
                    List<Room> filteredRooms = service.searchRoomsByPrice(min, max);
                    if (filteredRooms.isEmpty()) {
                        System.out.println("No rooms found in this price range.");
                    } else {
                        filteredRooms.forEach(System.out::println);
                    }
                    break;

                case 7:
                    List<Booking> bookings = service.viewAllBookings();
                    if (bookings.isEmpty()) {
                        System.out.println("No bookings found.");
                    } else {
                        bookings.forEach(System.out::println);
                    }
                    break;

                case 8:
                    System.out.print("Enter Booking ID to cancel: ");
                    int bookingId = sc.nextInt();
                    service.cancelBooking(bookingId);
                    break;

                case 9:
                    System.out.println("Total Bookings Count: " + service.getTotalBookingsCount());
                    break;

                case 0:
                    System.out.println("Exiting... Thank you!");
                    HibernateUtil.shutdown();
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (choice != 0);

        sc.close();
    }
}