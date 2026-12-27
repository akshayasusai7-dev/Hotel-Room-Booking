package com.anudip.hotel.service;

import com.anudip.hotel.entity.*;
import java.util.List;

public interface HotelService {
    void addRoom(String roomNumber, String roomType, double pricePerNight);
    void registerGuest(String name, String phone, String proofType, String proofNumber);
    void addAmenity(String name, double extraCost);
    void bookRoom(int guestId, int roomId, int days, List<Integer> amenityIds);
    void cancelBooking(int bookingId);

    List<Room> viewAvailableRooms();
    List<Room> searchRoomsByPrice(double minPrice, double maxPrice);
    List<Booking> viewAllBookings();
    List<Amenity> viewAllAmenities();
    long getTotalBookingsCount();
}