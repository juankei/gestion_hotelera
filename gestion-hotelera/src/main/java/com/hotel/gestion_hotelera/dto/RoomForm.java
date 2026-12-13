package com.hotel.gestion_hotelera.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
// Formulario para la creación o edición de una habitación
public class RoomForm {

    // ID del hotel al que pertenece la habitación
    private int hotelId;

    // Número de la habitación
    @NotBlank(message = "El número de habitación es obligatorio")
    private String number;

    // Tipo de habitación (individual, doble, suite, etc.)
    @NotBlank(message = "El tipo es obligatorio")
    private String type;
    // Capacidad máxima de la habitación
    @Min(value = 1, message = "La capacidad mínima es 1")
    @Max(value = 10, message = "La capacidad máxima es 10")
    private int maxCapacity = 1;
    // Precio por noche de la habitación
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0")
    private BigDecimal pricePerNight;

    // Descripción de la habitación
    private String description;

    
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
}
