package com.hotel.gestion_hotelera.services;


import com.hotel.gestion_hotelera.dto.HotelForm;
import com.hotel.gestion_hotelera.exception.*;
import com.hotel.gestion_hotelera.model.*;
import com.hotel.gestion_hotelera.repository.HotelRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashSet;

@Service
public class HotelService {
    // Repositorio de hoteles y servicio de usuarios
    private final HotelRepository hotelRepository;
    // Servicio de usuarios
    private final UserService userService;

    // constructor del servicio de hoteles
    public HotelService(HotelRepository hotelRepository, UserService userService) {
        this.hotelRepository = hotelRepository;
        this.userService = userService;
    }
    // Obtiene un hotel por su ID, lanza excepción si no existe
    public Hotel getById(int id) {
        for (Hotel h : hotelRepository.findAll()) {
            if (h.getId() == id) {
                return h;
            }
        }
        throw new ResourceNotFoundException("Hotel no encontrado");
    }

    // Hoteles que el usuario puede gestionar
    public List<Hotel> findManageable(String email) {
        User actor = userService.getByEmail(email);
        if (actor.getRole() == Role.ADMIN) {
            return hotelRepository.findAll();
        }
        if (actor.getRole() == Role.RECEPCIONISTA) {
            List<Hotel> result = new ArrayList<>();
            for (Hotel h : hotelRepository.findAll()) {
                if (actor.getAssignedHotelIds().contains(h.getId())) {
                    result.add(h);
                }
            }
            return result;
        }
        throw new ForbiddenOperationException("No tienes permiso para gestionar hoteles");
    }

    // La regla de permisos vive SOLO aquí; RoomService y los controladores la reutilizan
    public void checkCanManage(String email, int hotelId) {
        User actor = userService.getByEmail(email);
        if (actor.getRole() == Role.ADMIN) return;
        if (actor.getRole() == Role.RECEPCIONISTA
                && actor.getAssignedHotelIds().contains(hotelId)) return;
        throw new ForbiddenOperationException("No tienes permiso sobre este hotel");
    }

    public Hotel create(String email, HotelForm form) {
        requireAdmin(email);
        Hotel hotel = new Hotel(0, form.getName().trim(), form.getLocation().trim(),
                form.getCategory());
        return hotelRepository.save(hotel);
    }

    public Hotel update(String email, int hotelId, HotelForm form) {
        checkCanManage(email, hotelId);
        Hotel hotel = getById(hotelId);
        hotel.setName(form.getName().trim());
        hotel.setLocation(form.getLocation().trim());
        hotel.setCategory(form.getCategory());
        return hotelRepository.save(hotel);
    }

    private void requireAdmin(String email) {
        if (userService.getByEmail(email).getRole() != Role.ADMIN) {
            throw new ForbiddenOperationException("Solo un administrador puede hacer esto");
        }
    }

    public void assignHotels(String adminEmail, int userId, List<Integer> hotelIds) {
    requireAdmin(adminEmail);
    Set<Integer> ids = new HashSet<>();
    for (int hotelId : hotelIds) {
        getById(hotelId);          // lanza 404 si el hotel no existe
        ids.add(hotelId);
    }
    userService.setAssignedHotels(userId, ids);
}
}