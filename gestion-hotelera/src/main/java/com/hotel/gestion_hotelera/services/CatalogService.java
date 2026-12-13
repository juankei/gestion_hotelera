package com.hotel.gestion_hotelera.services;

import java.time.LocalDate;
import com.hotel.gestion_hotelera.dto.RoomResult;
import com.hotel.gestion_hotelera.dto.RoomSearchForm;
import com.hotel.gestion_hotelera.exception.InvalidDataException;
import com.hotel.gestion_hotelera.exception.ResourceNotFoundException;
import com.hotel.gestion_hotelera.model.Hotel;
import com.hotel.gestion_hotelera.model.Room;
import com.hotel.gestion_hotelera.repository.HotelRepository;
import com.hotel.gestion_hotelera.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CatalogService {
    // Servicio de catálogo que maneja la búsqueda de habitaciones y hoteles activos
    private final RoomRepository roomRepository;
    // Repositorio de habitaciones
    private final HotelRepository hotelRepository;
    // Repositorio de hoteles
    private final ReservationService reservationService;

    public CatalogService(RoomRepository roomRepository,HotelRepository hotelRepository,ReservationService reservationService) {
        this.roomRepository = roomRepository;
        this.hotelRepository = hotelRepository;
        this.reservationService = reservationService;
    }
    // Buscar hoteles activos
    public List<Hotel> findActiveHotels() {
        List<Hotel> activeHotels = new ArrayList<>();

        for (Hotel hotel : hotelRepository.findAll()) {
            if (hotel.isActive()) {
                activeHotels.add(hotel);
            }
        }

        return activeHotels;
    }
    // Buscar habitaciones que cumplan con los filtros de búsqueda y estén disponibles
    public List<RoomResult> search(RoomSearchForm f) {
        validate(f);
        List<RoomResult> results;
        List<Hotel> hotels;
        List<Room> rooms;
        results = new ArrayList<>();

        hotels = findActiveHotels();
        rooms = roomRepository.findAll();

        for (Room room : rooms) {
        Hotel hotelEncontrado;
            // Comprobar que la habitación está activa
            if (!room.isActive()) {
                continue;
            }

            // Buscar el hotel de la habitación
            hotelEncontrado = null;

            for (Hotel hotel : hotels) {
                if (hotel.getId() == room.getHotelId()) {
                    hotelEncontrado = hotel;
                    break;
                }
            }

            // Si no encontramos el hotel, pasamos a la siguiente habitación
            if (hotelEncontrado == null) {
                continue;
            }

            // Comprobar si cumple los filtros de búsqueda
            if (!matchesFilters(room, f)) {
                continue;
            }

            // Añadir el resultado
            results.add(new RoomResult(room, hotelEncontrado));
        }

        // Ordenar los resultados
        results.sort(buildComparator(f.getSort()));

        return results;
    }

    // Todos los filtros se aplican a la vez; los vacíos se ignoran
    private boolean matchesFilters(Room r, RoomSearchForm f) {
        
        // Filtro por hotel
        if (f.getHotelId() != null && r.getHotelId() != f.getHotelId()) return false;

        // Filtro por tipo de habitación
        if (f.getType() != null && !f.getType().isBlank()&& !r.getType().equalsIgnoreCase(f.getType())) return false;
        
        // Filtro por capacidad
        if (f.getGuests() != null && r.getMaxCapacity() < f.getGuests()) return false;
        
        // Filtro por precio mínimo
        if (f.getMinPrice() != null && r.getPricePerNight().compareTo(f.getMinPrice()) < 0) return false;
        
        // Filtro por precio máximo
        if (f.getMaxPrice() != null && r.getPricePerNight().compareTo(f.getMaxPrice()) > 0) return false;

        // Disponibilidad: depende de las fechas y de las reservas existentes
        if (f.getCheckIn() != null && f.getCheckOut() != null) {
            return reservationService.isRoomAvailable(r.getId(), f.getCheckIn(), f.getCheckOut());
        }
        return true;
    }
    
    // Construye un comparador para ordenar los resultados según el criterio de ordenación
    private Comparator<RoomResult> buildComparator(String sort) {
        // Comparador por precio ascendente o descendente, o por defecto por nombre de hotel y número de habitación
        if ("asc".equals(sort)) {
            return Comparator.comparing(rr -> rr.getRoom().getPricePerNight());
        }
        // comparador por precio descendente
        if ("desc".equals(sort)) {
            return Comparator.comparing((RoomResult rr) -> rr.getRoom().getPricePerNight()).reversed();
        }
        // comparador por defecto: nombre de hotel y número de habitación
        return Comparator.comparing((RoomResult rr) -> rr.getHotel().getName())
                .thenComparing(rr -> rr.getRoom().getNumber());
    }

    // Valida los datos del formulario de búsqueda de habitaciones
    private void validate(RoomSearchForm f) {
        BigDecimal min;
        BigDecimal max;
        boolean hasIn;
        boolean hasOut;
        
        // Validar que la capacidad sea al menos 1
        if (f.getGuests() != null && f.getGuests() < 1) {
            throw new InvalidDataException("La capacidad debe ser al menos 1");
        }
        // Validar que los precios no sean negativos y que el mínimo no sea mayor que el máximo
        min = f.getMinPrice();
        max = f.getMaxPrice();

        // Validar que los precios no sean negativos 
        if ((min != null && min.signum() < 0) || (max != null && max.signum() < 0)) {
            throw new InvalidDataException("Los precios no pueden ser negativos");
        }
        // Validar que el precio mínimo no sea mayor que el máximo
        if (min != null && max != null && min.compareTo(max) > 0) {
            throw new InvalidDataException("El precio mínimo no puede ser mayor que el máximo");
        }
        // Validar que las fechas de entrada y salida estén presentes y sean coherentes
        hasIn = f.getCheckIn() != null;
        hasOut = f.getCheckOut() != null;
        // Validar que si se indica una fecha de entrada, también se indique la de salida y viceversa
        if (hasIn != hasOut) {
            throw new InvalidDataException("Indica la fecha de entrada y la de salida");
        }
        // Validar que la fecha de entrada no sea posterior a la de salida
        if (hasIn) {
            reservationService.validateDates(f.getCheckIn(), f.getCheckOut());
        }
    }

    // Obtiene una habitación visible (activa) junto con su hotel visible (activo) por ID de habitación
    public RoomResult getVisibleRoom(int roomId) {

        // Buscar la habitación
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Habitación no encontrada"));

        // Buscar el hotel al que pertenece
        Hotel hotel = hotelRepository.findById(room.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel no encontrado"));

        // Comprobar que la habitación y el hotel están activos
        if (room.isActive() == false || hotel.isActive() == false) {
            throw new ResourceNotFoundException("Habitación no encontrada");
        }

        // Devolver la habitación junto con su hotel
        return new RoomResult(room, hotel);
    }
}