package com.example.bookingsapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "number")
    private String number;
    private int capacity;
    @Column(name = "nightly_rate")
    private BigDecimal nightlyRate;
    private String description;

    protected Room() {}

    public Room(String number, int capacity, BigDecimal nightlyRate, String description) {
        this.number = number;
        this.capacity = capacity;
        this.nightlyRate = nightlyRate;
        this.description = description;
    }

    public Integer getId() { return id; }
    public String getNumber() { return number; }
    public int getCapacity() { return capacity; }
    public BigDecimal getNightlyRate() { return nightlyRate; }
    public String getDescription() { return description; }
    public void setNightlyRate(BigDecimal nightlyRate) { this.nightlyRate = nightlyRate; }
    public void setDescription(String description) { this.description = description; }
}
