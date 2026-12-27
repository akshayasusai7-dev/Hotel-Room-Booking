package com.anudip.hotel.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "guests")
public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "guest_name", nullable = false, length = 100)
    private String name;

    @Column(name = "phone", nullable = false, length = 15)
    private String phone;

    // @OneToOne Mapping: One Guest has One IDProof
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_proof_id")
    private IDProof idProof;

    // @OneToMany Mapping: One Guest can have Many Bookings
    @OneToMany(mappedBy = "guest", cascade = CascadeType.ALL)
    private List<Booking> bookings = new ArrayList<>();

    public Guest() {}

    public Guest(String name, String phone, IDProof idProof) {
        this.name = name;
        this.phone = phone;
        this.idProof = idProof;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public IDProof getIdProof() { return idProof; }
    public void setIdProof(IDProof idProof) { this.idProof = idProof; }

    public List<Booking> getBookings() { return bookings; }
    public void setBookings(List<Booking> bookings) { this.bookings = bookings; }

    @Override
    public String toString() {
        return "Guest [ID=" + id + ", Name=" + name + ", Phone=" + phone + ", IDProof=" + idProof + "]";
    }
}