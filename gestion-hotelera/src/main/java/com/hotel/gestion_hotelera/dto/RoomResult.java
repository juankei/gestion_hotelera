package com.hotel.gestion_hotelera.dto;

import com.hotel.gestion_hotelera.model.Hotel;
import com.hotel.gestion_hotelera.model.Room;
// Resultado de la consulta de una habitación junto con su hotel asociado
public class RoomResult {
    
    private final Room room;
    private final Hotel hotel;

    public RoomResult(Room room, Hotel hotel) {
        this.room = room;
        this.hotel = hotel;
    }

    public Room getRoom() { return room; }
    public Hotel getHotel() { return hotel; }
}