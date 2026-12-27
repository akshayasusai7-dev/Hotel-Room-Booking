package com.anudip.hotel.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "amenities")
public class Amenity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "amenity_name", nullable = false, unique = true, length = 50)
    private String name; // Example: WiFi, Breakfast, Spa

    @Column(name = "extra_cost", nullable = false)
    private double extraCost;

    @ManyToMany(mappedBy = "amenities")
    private List<Booking> bookings = new ArrayList<>();

    public Amenity() {}

    public Amenity(String name, double extraCost) {
        this.name = name;
        this.extraCost = extraCost;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getExtraCost() { return extraCost; }
    public void setExtraCost(double extraCost) { this.extraCost = extraCost; }

    public List<Booking> getBookings() { return bookings; }
    public void setBookings(List<Booking> bookings) { this.bookings = bookings; }

    @Override
    public String toString() {
        return name + " (Rs." + extraCost + ")";
    }
}