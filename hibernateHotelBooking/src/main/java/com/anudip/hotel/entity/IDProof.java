package com.anudip.hotel.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "id_proofs")
public class IDProof {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "proof_type", nullable = false, length = 50)
    private String proofType; // Example: Aadhaar, Passport

    @Column(name = "proof_number", nullable = false, unique = true, length = 50)
    private String proofNumber;

    public IDProof() {}

    public IDProof(String proofType, String proofNumber) {
        this.proofType = proofType;
        this.proofNumber = proofNumber;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getProofType() { return proofType; }
    public void setProofType(String proofType) { this.proofType = proofType; }

    public String getProofNumber() { return proofNumber; }
    public void setProofNumber(String proofNumber) { this.proofNumber = proofNumber; }

    @Override
    public String toString() {
        return proofType + " (" + proofNumber + ")";
    }
}