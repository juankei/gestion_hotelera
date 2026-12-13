package com.hotel.gestion_hotelera.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Formulario para las fechas de reserva
public class ReservationDatesForm {
    // Fecha de entrada del usuario
    // La fecha de entrada es obligatoria y debe ser hoy o en el futuro
    @NotNull(message = "La fecha de entrada es obligatoria")
    // La fecha de entrada no puede ser anterior a hoy
    @FutureOrPresent(message = "La fecha de entrada no puede ser anterior a hoy")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate checkIn;

    // Fecha de salida del usuario
    @NotNull(message = "La fecha de salida es obligatoria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate checkOut;

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut) {
        this.checkOut = checkOut;
    }
}
