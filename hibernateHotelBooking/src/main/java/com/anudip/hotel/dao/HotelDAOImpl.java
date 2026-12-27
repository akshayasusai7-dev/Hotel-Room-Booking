package com.anudip.hotel.dao;

import com.anudip.hotel.entity.*;
import com.anudip.hotel.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class HotelDAOImpl implements HotelDAO {

    @Override
    public void saveRoom(Room room) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(room);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void saveGuest(Guest guest) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(guest); // Automatically saves IDProof (CascadeType.ALL)
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void saveAmenity(Amenity amenity) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(amenity);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void saveBooking(Booking booking) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(booking);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public Room getRoomById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Room.class, id);
        }
    }

    @Override
    public Guest getGuestById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Guest.class, id);
        }
    }

    @Override
    public Amenity getAmenityById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Amenity.class, id);
        }
    }

    @Override
    public Booking getBookingById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Booking.class, id);
        }
    }

    @Override
    public void updateRoom(Room room) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(room);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    @Override
    public void deleteBooking(int bookingId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Booking booking = session.get(Booking.class, bookingId);
            if (booking != null) {
                // Make the room available again when booking is cancelled
                Room room = booking.getRoom();
                room.setAvailable(true);
                session.merge(room);
                session.remove(booking);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // HQL 1: Get Available Rooms sorted by price
    @Override
    public List<Room> getAvailableRooms() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Room r WHERE r.available = true ORDER BY r.pricePerNight ASC";
            return session.createQuery(hql, Room.class).list();
        }
    }

    // HQL 2: Filter Rooms by Price Range (BETWEEN & Named Parameters)
    @Override
    public List<Room> getRoomsByPriceRange(double minPrice, double maxPrice) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Room r WHERE r.pricePerNight BETWEEN :min AND :max ORDER BY r.pricePerNight ASC";
            Query<Room> query = session.createQuery(hql, Room.class);
            query.setParameter("min", minPrice);
            query.setParameter("max", maxPrice);
            return query.list();
        }
    }

    // HQL 3: Get All Bookings
    @Override
    public List<Booking> getAllBookings() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Booking", Booking.class).list();
        }
    }

    // HQL 4: Get All Amenities
    @Override
    public List<Amenity> getAllAmenities() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Amenity", Amenity.class).list();
        }
    }

    // HQL 5: Aggregate Function (COUNT)
    @Override
    public long getTotalBookingsCount() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(b) FROM Booking b";
            return session.createQuery(hql, Long.class).uniqueResult();
        }
    }
}