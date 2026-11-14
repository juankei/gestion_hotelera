package com.hotel.gestion_hotelera.dto;

import jakarta.validation.constraints.*;

public class HotelForm {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    @NotBlank(message = "La ubicación es obligatoria")
    private String location;

    @Min(value = 1, message = "La categoría mínima es 1")
    @Max(value = 5, message = "La categoría máxima es 5")
    private int category = 3;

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
}