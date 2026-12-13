package com.hotel.gestion_hotelera.dto;

import com.hotel.gestion_hotelera.model.Reservation;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReservationResponse {

    private final int id;
    private final String clientEmail;
    private final int roomId;
    private final int hotelId;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int guests;
    private final BigDecimal pricePerNight;
    private final BigDecimal total;
    private final String status;

    public ReservationResponse(Reservation r) {
        this.id = r.getId();
        this.clientEmail = r.getClient().getEmail();
        this.roomId = r.getRoom().getId();
        this.hotelId = r.getRoom().getHotelId();
        this.checkIn = r.getCheckIn();
        this.checkOut = r.getCheckOut();
        this.guests = r.getGuests();
        this.pricePerNight = r.getPricePerNight();
        this.total = r.getTotal();
        this.status = r.getStatus().name();
    }

    public int getId() { return id; }
    public String getClientEmail() { return clientEmail; }
    public int getRoomId() { return roomId; }
    public int getHotelId() { return hotelId; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getGuests() { return guests; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public BigDecimal getTotal() { return total; }
    public String getStatus() { return status; }
}
