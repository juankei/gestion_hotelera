package com.hotel.gestion_hotelera.model;

import java.math.BigDecimal;

public class Room {
    private int id;
    private int hotelId;
    private String number;
    private String type;            // "SENCILLA", "DOBLE", "SUITE"...
    private int maxCapacity;
    private BigDecimal pricePerNight;
    private String description;
    private boolean active;         // false = fuera de servicio

    public Room(int id, int hotelId, String number, String type,
                int maxCapacity, BigDecimal pricePerNight, String description) {
        this.id = id;
        this.hotelId = hotelId;
        this.number = number;
        this.type = type;
        this.maxCapacity = maxCapacity;
        this.pricePerNight = pricePerNight;
        this.description = description;
        this.active = true;
    }

    // getters y setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getHotelId() {
        return hotelId;
    }

    public void setHotelId(int hotelId) {
        this.hotelId = hotelId;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}