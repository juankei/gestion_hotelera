package com.hotel.gestion_hotelera.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class User {
    private int id;
    private String name;
    private String email;
    private String passwordHash;
    private LocalDate registrationDate;
    private boolean active;
    private Role role;
    private Set<Integer> assignedHotelIds = new HashSet<>();

    public User(int id, String name, String email, String passwordHash, Role role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.registrationDate = LocalDate.now();
        this.active = true;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public boolean isActive() {
        return active;
    }

    public Role getRole() {
        return role;
    }

    public Set<Integer> getAssignedHotelIds() {
        return assignedHotelIds;
    }

    public void setAssignedHotelIds(Set<Integer> assignedHotelIds) {
        this.assignedHotelIds = assignedHotelIds;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
    public void setRole(Role role) {
        this.role = role;
    }
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }
    public void setId(int id) {
        this.id = id;
    }
}