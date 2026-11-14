package com.hotel.gestion_hotelera.model;

public class Hotel {
    private int id;
    private String name;
    private String location;
    private int category;      
    private boolean active;

    public Hotel(int id, String name, String location, int category) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.category = category;
        this.active = true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getCategory() {
        return category;
    }

    public void setCategory(int category) {
        this.category = category;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}