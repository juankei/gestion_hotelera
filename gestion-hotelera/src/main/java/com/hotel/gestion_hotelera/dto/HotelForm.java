package com.hotel.gestion_hotelera.dto;

import jakarta.validation.constraints.*;
// Formulario para la creación o edición de un hotel
public class HotelForm {

    // Nombre del hotel
    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    // Ubicación del hotel
    @NotBlank(message = "La ubicación es obligatoria")
    private String location;

    // Categoría del hotel (1 a 5)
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