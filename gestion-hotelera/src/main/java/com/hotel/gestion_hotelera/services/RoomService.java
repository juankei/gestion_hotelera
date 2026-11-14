package com.hotel.gestion_hotelera.services;
import com.hotel.gestion_hotelera.dto.RoomForm;
import com.hotel.gestion_hotelera.exception.*;
import com.hotel.gestion_hotelera.model.Room;
import com.hotel.gestion_hotelera.repository.ReservationRepository;
import com.hotel.gestion_hotelera.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class RoomService {
    // Servicio para gestionar habitaciones de hoteles
    private final RoomRepository roomRepository;
    // Repositorio para gestionar reservas de habitaciones
    private final ReservationRepository reservationRepository;
    // Servicio para gestionar hoteles
    private final HotelService hotelService;
    // Constructor del servicio de habitaciones
    public RoomService(RoomRepository roomRepository,ReservationRepository reservationRepository,HotelService hotelService) {
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
        this.hotelService = hotelService;
    }
    // Buscar habitaciones por hotel, comprobando permisos
    public List<Room> findByHotel(String email, int hotelId) {
        hotelService.checkCanManage(email, hotelId);
        hotelService.getById(hotelId);
        return roomRepository.findByHotelId(hotelId);
    }
    // Obtener una habitación para gestión, comprobando permisos sobre su hotel
    public Room getForManagement(String email, int roomId) {
        for (Room r : roomRepository.findAll()) {
            if (r.getId() == roomId) {
                hotelService.checkCanManage(email, r.getHotelId());
                return r;
            }
        }
        throw new ResourceNotFoundException("Habitación no encontrada");
    }

    // Crear una nueva habitación en un hotel, comprobando permisos
    public Room create(String email, RoomForm form) {
        hotelService.checkCanManage(email, form.getHotelId());
        hotelService.getById(form.getHotelId());

        String number = form.getNumber().trim();
        if (roomRepository.existsByHotelIdAndNumber(form.getHotelId(), number)) {
            throw new ConflictException("Ya existe la habitación " + number + " en este hotel");
        }
        Room room = new Room(0, form.getHotelId(), number, form.getType().trim(),
                form.getMaxCapacity(), form.getPricePerNight(), form.getDescription());
        return roomRepository.save(room);
    }

    // Actualizar los datos de una habitación existente, comprobando permisos
    public Room update(String email, int roomId, RoomForm form) {
        Room room = getForManagement(email, roomId);   // comprueba permiso sobre SU hotel

        String number = form.getNumber().trim();
        if (roomRepository.existsByHotelIdAndNumberExcluding(room.getHotelId(), number, roomId)) {
            throw new ConflictException("Ya existe la habitación " + number + " en este hotel");
        }
        room.setNumber(number);
        room.setType(form.getType().trim());
        room.setMaxCapacity(form.getMaxCapacity());
        room.setPricePerNight(form.getPricePerNight());   // las reservas ya hechas conservan su precio
        room.setDescription(form.getDescription());
        return roomRepository.save(room);
    }

    // Retirar una habitación (dejarla fuera de servicio), si no tiene reservas vigentes que la bloqueen
    public void retire(String email, int roomId) {
        Room room = getForManagement(email, roomId);
        LocalDate today = LocalDate.now();

        boolean hasActiveBookings = reservationRepository.findByRoomId(roomId).stream()
                .anyMatch(r -> r.blocksDates() && r.getCheckOut().isAfter(today));
                
        if (hasActiveBookings) {
            throw new ConflictException(
                    "No se puede retirar: tiene reservas pendientes o confirmadas vigentes");
        }
        room.setActive(false);
        roomRepository.save(room);
    }

    // Reactivar una habitación previamente retirada
    public void reactivate(String email, int roomId) {
        Room room = getForManagement(email, roomId);
        room.setActive(true);
        roomRepository.save(room);
    }
}