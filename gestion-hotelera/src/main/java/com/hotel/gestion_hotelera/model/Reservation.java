package com.hotel.gestion_hotelera.model;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Reservation {
    private int id;
    private User client;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int guests;
    private LocalDateTime createdAt;
    private BigDecimal pricePerNight;   // tarifa congelada al reservar
    private String promoCode;           // null si no se usó
    private BigDecimal discountAmount;  // 0 si no hay descuento
    private BigDecimal total;
    private ReservationStatus status;

public Reservation(int id, User client, Room room, LocalDate checkIn, LocalDate checkOut,
                   int guests, LocalDateTime createdAt, BigDecimal pricePerNight,
                   BigDecimal total, ReservationStatus status) {
    this.id = id;
    this.client = client;
    this.room = room;
    this.checkIn = checkIn;
    this.checkOut = checkOut;
    this.guests = guests;
    this.createdAt = createdAt;
    this.pricePerNight = pricePerNight;
    this.total = total;
    this.status = status;
}

    // getters y setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public User getClient() {
        return client;
    }

    public void setClient(User client) {
        this.client = client;
    }
    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }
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
    public int getGuests() {
        return guests;
    }

    public void setGuests(int guests) {
        this.guests = guests;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }
    public String getPromoCode() {
        return promoCode;
    }

    public void setPromoCode(String promoCode) {
        this.promoCode = promoCode;
    }
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }
    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

        public long getNights() {
        return java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean blocksDates() {
        return status == ReservationStatus.PENDIENTE || status == ReservationStatus.CONFIRMADA;
    }
}