package com.hotel.gestion_hotelera.services;


import com.hotel.gestion_hotelera.exception.*;
import com.hotel.gestion_hotelera.model.*;
import com.hotel.gestion_hotelera.repository.ReservationRepository;
import com.hotel.gestion_hotelera.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.hotel.gestion_hotelera.model.ReservationStatus.*;@Service 
public class ReservationService {
    // Repositorios y servicios necesarios para gestionar reservas
    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final UserService userService;
    // Constructor del servicio de reservas
    public ReservationService(ReservationRepository reservationRepository, RoomRepository roomRepository, UserService userService){
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.userService = userService;

    }
    // Crea una nueva reserva para un cliente
    public Reservation create(String email, int roomId, LocalDate checkIn,LocalDate checkOut, int guests) {
        User client;
        Room room;
        Reservation reservation;
        // Obtener el cliente y la habitación, y validar la reserva
        client = getClientOrFail(email);
        room = getBookableRoom(roomId);
        validateBooking(room, checkIn, checkOut, guests);

        reservation = buildReservation(client, room, checkIn, checkOut, guests);
        
        return reservationRepository.save(reservation);
    }

    // Solo los clientes pueden reservar
    private User getClientOrFail(String email) {
        User client;
        // Obtener el cliente a partir del email
        client = userService.getByEmail(email);
        // Verificar que el usuario es un cliente
        if (client.getRole() != Role.CLIENTE) {
            throw new ForbiddenOperationException("Solo los clientes pueden crear reservas");
        }
        return client;
    }

    // La habitación debe existir y estar activa para poder reservarla
    private Room getBookableRoom(int roomId) {
        Room room;
        // Buscar la habitación por su ID y lanzar excepción si no existe
        room = roomRepository.findById(roomId).orElseThrow(() -> new ResourceNotFoundException("Habitación no encontrada"));
        // Verificar que la habitación está activa
        if (!room.isActive()) {
            throw new InvalidDataException("La habitación no está disponible");
        }
        return room;
    }

    // Fechas, capacidad y disponibilidad
    private void validateBooking(Room room, LocalDate checkIn, LocalDate checkOut, int guests) {
        // Validar que las fechas son correctas
        validateDates(checkIn, checkOut);
        // Verificar que el número de huéspedes es válido
        if (guests < 1 || guests > room.getMaxCapacity()) {
            throw new InvalidDataException("Número de huéspedes no válido (máximo " + room.getMaxCapacity() + ")");
        }
        // Comprobar conflictos de disponibilidad de la habitación en las fechas indicadas
        if (hasConflict(room.getId(), checkIn, checkOut, 0)) {
            throw new ConflictException("La habitación no está disponible en esas fechas");
        }
    }

    // El precio SIEMPRE se calcula en el servidor
    private BigDecimal calculateTotal(BigDecimal pricePerNight, LocalDate checkIn, LocalDate checkOut) {
        long nights;
        // Calcular el número de noches entre la fecha de entrada y salida
        nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        // Multiplicar el precio por noche por el número de noches
        return pricePerNight.multiply(BigDecimal.valueOf(nights));
    }

    private Reservation buildReservation(User client, Room room, LocalDate checkIn,LocalDate checkOut, int guests) {
        Reservation r;
        // Construir la reserva con los datos proporcionados y calcular el total
        r = new Reservation(0, client, room, checkIn, checkOut, guests,
                LocalDateTime.now(), room.getPricePerNight(),
                calculateTotal(room.getPricePerNight(), checkIn, checkOut), PENDIENTE);
        return r;
    }

    // DISPONIBILIDAD 
    // Comprueba si una habitación está disponible en las fechas indicadas
    public boolean isRoomAvailable(int roomId, LocalDate checkIn, LocalDate checkOut) {
        return !hasConflict(roomId, checkIn, checkOut, 0);
    }

    // Dos estancias chocan si cada una empieza antes de que termine la otra.
    // Así 10-15 y 15-18 NO chocan. excludeId permite ignorar la propia reserva al modificar.
    private boolean hasConflict(int roomId, LocalDate in, LocalDate out, int excludeId) {
        // recorrer todas las reservas de la habitación y comprobar si hay conflicto de fechas
        for (Reservation r : reservationRepository.findByRoomId(roomId)) {
            // Ignorar la reserva actual si coincide con excludeId
            if (r.getId() == excludeId) continue;
            // Ignorar reservas que no bloquean fechas
            if (!r.blocksDates()) continue;
            // Comprobar si las fechas se solapan
            if (in.isBefore(r.getCheckOut()) && r.getCheckIn().isBefore(out)) {
                return true;
            }
        }
        return false;
    }
    // VALIDACIONES 
    // Valida que las fechas de entrada y salida sean correctas
    public void validateDates(LocalDate in, LocalDate out) {
        // Comprobar que las fechas no sean nulas
        if (in == null || out == null) {
            throw new InvalidDataException("Las fechas de entrada y salida son obligatorias");
        }
        // Comprobar que la fecha de salida sea posterior a la de entrada
        if (!out.isAfter(in)) {
            throw new InvalidDataException("La fecha de salida debe ser posterior a la de entrada");
        }
        // Comprobar que la fecha de entrada no sea anterior a hoy
        if (in.isBefore(LocalDate.now())) {
            throw new InvalidDataException("La fecha de entrada no puede ser anterior a hoy");
        }
    }

        // CONSULTAR 
    // Obtiene una reserva específica para un usuario, verificando permisos
    public Reservation getForUser(int id, String email){
        // Recuperar la reserva y el usuario, y verificar permisos
        Reservation r;
        User u;
        boolean allowed;
        // Inicializar variables

        r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada"));
        
        
        u = userService.getByEmail(email);

        // Comprobar si el usuario tiene permiso para ver la reserva
        allowed = switch (u.getRole()) {
            case ADMIN -> true;
            case RECEPCIONISTA -> u.getAssignedHotelIds().contains(r.getRoom().getHotelId());
            case CLIENTE -> r.getClient().getId() == u.getId();
        };
        if (!allowed) {
            throw new ForbiddenOperationException("No tienes permiso para ver esta reserva");
        }
        return r;
  
    }  
    // Obtiene todas las reservas accesibles para un usuario, según su rol
    public List<Reservation> findForUser(String email) {
        User u;
        u = userService.getByEmail(email);
        // Recuperar el usuario y determinar qué reservas puede ver
        return switch (u.getRole()) {
            case ADMIN -> reservationRepository.findAll();
            case RECEPCIONISTA -> reservationRepository.findAll().stream()
                    .filter(r -> u.getAssignedHotelIds().contains(r.getRoom().getHotelId()))
                    .toList();
            case CLIENTE -> reservationRepository.findByClientId(u.getId());
        };
    } 

    // MODIFICAR FECHAS
    // Permite a un usuario modificar las fechas de una reserva, verificando permisos y disponibilidad
    public Reservation modifyDates(String email, int id, LocalDate newIn, LocalDate newOut) {
        Reservation r;
        User actor;
        BigDecimal total;
        // Recuperar la reserva y el usuario actor, y calcular el nuevo total
        r = getForUser(id, email);
        actor = userService.getByEmail(email);

        checkCanModify(r, actor);
        validateNewDates(r, newIn, newOut);

        total = calculateTotal(r.getPricePerNight(), newIn, newOut);

        // Validado todo: ahora sí se modifica
        r.setCheckIn(newIn);
        r.setCheckOut(newOut);
        r.setTotal(total);
        return reservationRepository.save(r);
    }

    // Estado y momento en que se permite modificar
    private void checkCanModify(Reservation r, User actor) {
        if (!r.blocksDates()) {
            throw new ConflictException("Solo se pueden modificar reservas pendientes o confirmadas");
        }
        requireStayNotStarted(r, actor, "modificar");
    }

    // Un cliente no puede tocar una reserva cuya estancia ya empezó (el mismo día sí puede)
    private void requireStayNotStarted(Reservation r, User actor, String action) {
        if (actor.getRole() == Role.CLIENTE && r.getCheckIn().isBefore(LocalDate.now())) {
            throw new ConflictException("No se puede " + action + " una reserva cuya estancia ya ha comenzado");
        }
    }

    // Fechas correctas y habitación libre, sin contar la propia reserva
    private void validateNewDates(Reservation r, LocalDate newIn, LocalDate newOut) {
        validateDates(newIn, newOut);
        if (hasConflict(r.getRoom().getId(), newIn, newOut, r.getId())) {
            throw new ConflictException("La habitación no está disponible en las nuevas fechas");
        }
    }

    // ESTADOS 
    // Confirmar, finalizar o cancelar una reserva según su estado y las reglas del negocio

    public Reservation confirm(String email, int id) {
        Reservation r;
        User actor;
        r = getForUser(id, email);
        actor = userService.getByEmail(email);

        // Un cliente puede confirmar el mismo día de entrada, pero no si la estancia ya empezó antes
        if (actor.getRole() == Role.CLIENTE && r.getCheckIn().isBefore(LocalDate.now())) {
            throw new ConflictException("No se puede confirmar una reserva cuya estancia ya ha comenzado");
        }
        return transition(r, CONFIRMADA);
    }

    public Reservation finish(String email, int id) {
        Reservation r;
        r = getForUser(id, email);
        requireStaff(email);
        return transition(r, FINALIZADA);
    }

    public Reservation cancel(String email, int id) {
        Reservation r;
        User actor;
        r = getForUser(id, email);
        actor = userService.getByEmail(email);
        
        // El cliente puede cancelar el mismo día de entrada, pero no si la estancia ya empezó antes
        if (actor.getRole() == Role.CLIENTE && r.getCheckIn().isBefore(LocalDate.now())) {
            throw new ConflictException("No se puede cancelar una reserva cuya estancia ya ha comenzado");
        }
        return transition(r, CANCELADA);
    }
    // Verifica que el usuario sea personal del hotel
    private void requireStaff(String email) {
        if (userService.getByEmail(email).getRole() == Role.CLIENTE) {
            throw new ForbiddenOperationException("Esta operación es solo para el personal del hotel");
        }
    }
    // Realiza la transición de estado de una reserva, verificando que sea válida
    private Reservation transition(Reservation r, ReservationStatus target) {
        if (!canTransition(r.getStatus(), target)) {
            throw new ConflictException("No se puede pasar una reserva de "
                    + r.getStatus() + " a " + target);
        }
        r.setStatus(target);
        return reservationRepository.save(r);
    }
    // método que determina si una transición de estado es válida 
    private static boolean canTransition(ReservationStatus from, ReservationStatus to) {
        return switch (from) {
            case PENDIENTE -> to == CONFIRMADA || to == CANCELADA;
            case CONFIRMADA -> to == CANCELADA || to == FINALIZADA;
            case CANCELADA, FINALIZADA -> false;
        };
    }
}

