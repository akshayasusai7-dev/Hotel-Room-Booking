package com.anudip.hotel.dao;

import com.anudip.hotel.entity.*;
import java.util.List;

public interface HotelDAO {
    // CRUD Operations
    void saveRoom(Room room);
    void saveGuest(Guest guest);
    void saveAmenity(Amenity amenity);
    void saveBooking(Booking booking);

    Room getRoomById(int id);
    Guest getGuestById(int id);
    Amenity getAmenityById(int id);
    Booking getBookingById(int id);

    void updateRoom(Room room);
    void deleteBooking(int bookingId);

    // HQL Queries
    List<Room> getAvailableRooms();
    List<Room> getRoomsByPriceRange(double minPrice, double maxPrice);
    List<Booking> getAllBookings();
    List<Amenity> getAllAmenities();
    long getTotalBookingsCount();
}