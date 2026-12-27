package com.anudip.hotel.service;

import com.anudip.hotel.dao.HotelDAO;
import com.anudip.hotel.dao.HotelDAOImpl;
import com.anudip.hotel.entity.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HotelServiceImpl implements HotelService {

    private final HotelDAO hotelDAO = new HotelDAOImpl();

    @Override
    public void addRoom(String roomNumber, String roomType, double pricePerNight) {
        if (pricePerNight <= 0) {
            System.out.println("Error: Price must be greater than 0.");
            return;
        }
        Room room = new Room(roomNumber, roomType, pricePerNight);
        hotelDAO.saveRoom(room);
        System.out.println("Room added successfully! Room ID: " + room.getId());
    }

    @Override
    public void registerGuest(String name, String phone, String proofType, String proofNumber) {
        IDProof idProof = new IDProof(proofType, proofNumber);
        Guest guest = new Guest(name, phone, idProof);
        hotelDAO.saveGuest(guest);
        System.out.println("Guest registered successfully! Guest ID: " + guest.getId());
    }

    @Override
    public void addAmenity(String name, double extraCost) {
        if (extraCost < 0) {
            System.out.println("Error: Cost cannot be negative.");
            return;
        }
        Amenity amenity = new Amenity(name, extraCost);
        hotelDAO.saveAmenity(amenity);
        System.out.println("Amenity added successfully! Amenity ID: " + amenity.getId());
    }

    @Override
    public void bookRoom(int guestId, int roomId, int days, List<Integer> amenityIds) {
        Guest guest = hotelDAO.getGuestById(guestId);
        if (guest == null) {
            System.out.println("Error: Guest not found with ID " + guestId);
            return;
        }

        Room room = hotelDAO.getRoomById(roomId);
        if (room == null) {
            System.out.println("Error: Room not found with ID " + roomId);
            return;
        }

        if (!room.isAvailable()) {
            System.out.println("Error: Room " + room.getRoomNumber() + " is already booked!");
            return;
        }

        if (days <= 0) {
            System.out.println("Error: Number of days must be at least 1.");
            return;
        }

        List<Amenity> selectedAmenities = new ArrayList<>();
        double amenitiesCost = 0;

        for (int amenityId : amenityIds) {
            Amenity amenity = hotelDAO.getAmenityById(amenityId);
            if (amenity != null) {
                selectedAmenities.add(amenity);
                amenitiesCost += amenity.getExtraCost();
            }
        }

        double totalAmount = (room.getPricePerNight() * days) + amenitiesCost;

        Booking booking = new Booking(LocalDate.now(), days, totalAmount, guest, room, selectedAmenities);
        hotelDAO.saveBooking(booking);

        // Mark room as unavailable
        room.setAvailable(false);
        hotelDAO.updateRoom(room);

        System.out.println("Booking successful! Booking ID: " + booking.getId() + " | Total Bill: Rs." + totalAmount);
    }

    @Override
    public void cancelBooking(int bookingId) {
        Booking booking = hotelDAO.getBookingById(bookingId);
        if (booking == null) {
            System.out.println("Error: Booking not found with ID " + bookingId);
            return;
        }
        hotelDAO.deleteBooking(bookingId);
        System.out.println("Booking ID " + bookingId + " cancelled and room is now available!");
    }

    @Override
    public List<Room> viewAvailableRooms() {
        return hotelDAO.getAvailableRooms();
    }

    @Override
    public List<Room> searchRoomsByPrice(double minPrice, double maxPrice) {
        return hotelDAO.getRoomsByPriceRange(minPrice, maxPrice);
    }

    @Override
    public List<Booking> viewAllBookings() {
        return hotelDAO.getAllBookings();
    }

    @Override
    public List<Amenity> viewAllAmenities() {
        return hotelDAO.getAllAmenities();
    }

    @Override
    public long getTotalBookingsCount() {
        return hotelDAO.getTotalBookingsCount();
    }
}