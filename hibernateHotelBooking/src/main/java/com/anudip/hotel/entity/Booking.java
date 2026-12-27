package com.anudip.hotel.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;

    @Column(name = "days", nullable = false)
    private int days;

    @Column(name = "total_amount", nullable = false)
    private double totalAmount;

    // @ManyToOne: Many Bookings belong to One Guest
    @ManyToOne
    @JoinColumn(name = "guest_id", nullable = false)
    private Guest guest;

    // @ManyToOne: Many Bookings belong to One Room
    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    // @ManyToMany: Many Bookings can include Many Amenities
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "booking_amenities",
        joinColumns = @JoinColumn(name = "booking_id"),
        inverseJoinColumns = @JoinColumn(name = "amenity_id")
    )
    private List<Amenity> amenities = new ArrayList<>();

    public Booking() {}

    public Booking(LocalDate checkInDate, int days, double totalAmount, Guest guest, Room room, List<Amenity> amenities) {
        this.checkInDate = checkInDate;
        this.days = days;
        this.totalAmount = totalAmount;
        this.guest = guest;
        this.room = room;
        this.amenities = amenities;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }

    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public Guest getGuest() { return guest; }
    public void setGuest(Guest guest) { this.guest = guest; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public List<Amenity> getAmenities() { return amenities; }
    public void setAmenities(List<Amenity> amenities) { this.amenities = amenities; }

    @Override
    public String toString() {
        return "Booking [ID=" + id + ", Guest=" + guest.getName() + ", Room=" + room.getRoomNumber() +
               ", CheckIn=" + checkInDate + ", Days=" + days + ", Total=Rs." + totalAmount +
               ", Amenities=" + amenities + "]";
    }
}