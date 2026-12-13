package com.hotel.gestion_hotelera.controller.web;

import com.hotel.gestion_hotelera.dto.HotelForm;
import com.hotel.gestion_hotelera.dto.RoomForm;
import com.hotel.gestion_hotelera.exception.ConflictException;
import com.hotel.gestion_hotelera.model.Hotel;
import com.hotel.gestion_hotelera.model.Room;
import com.hotel.gestion_hotelera.services.HotelService;
import com.hotel.gestion_hotelera.services.RoomService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/gestion")
public class GestionController {
    // Servicios de gestión de hoteles y habitaciones
    private final HotelService hotelService;
    // Servicio de gestión de habitaciones
    private final RoomService roomService;
    // Constructor de inyección de dependencias
    public GestionController(HotelService hotelService, RoomService roomService) {
        this.hotelService = hotelService;
        this.roomService = roomService;
    }

    // HOTELES 
    // Listar hoteles gestionables por el usuario
    @GetMapping("/hoteles")
    public String hotels(Principal principal, Model model) {
        // Agregar la lista de hoteles gestionables al modelo para la vista
        model.addAttribute("hotels", hotelService.findManageable(principal.getName()));
        return "gestion/hoteles";
    }
    // Crear nuevo hotel
    @GetMapping("/hoteles/nuevo")
    public String newHotel(Model model) {
        // Preparar el formulario para un nuevo hotel
        model.addAttribute("hotelForm", new HotelForm());
        // Establecer la acción del formulario para crear un nuevo hotel
        model.addAttribute("action", "/gestion/hoteles");
        return "gestion/hotel-form";
    }

    @PostMapping("/hoteles")
    // Procesar creación de nuevo hotel
    public String createHotel(@Valid @ModelAttribute("hotelForm") HotelForm form,
                              BindingResult result, Principal principal, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("action", "/gestion/hoteles");
            return "gestion/hotel-form";
        }
        // Procesar creación de nuevo hotel
        hotelService.create(principal.getName(), form);   // 403 si no es ADMIN
        return "redirect:/gestion/hoteles";
    }
    // Editar hotel existente
    @GetMapping("/hoteles/{id}/editar")
    public String editHotel(@PathVariable int id, Principal principal, Model model) {
        hotelService.checkCanManage(principal.getName(), id);
        // Obtener hotel a editar
        Hotel h = hotelService.getById(id);
        // Rellenar formulario con datos del hotel existente
        HotelForm form = new HotelForm();
        // Copiar datos del hotel existente al formulario
        form.setName(h.getName());
        form.setLocation(h.getLocation());
        form.setCategory(h.getCategory());
        // Fin de copia de datos al formulario
        model.addAttribute("hotelForm", form);
        // Agregar ID del hotel al modelo para el formulario
        model.addAttribute("action", "/gestion/hoteles/" + id);
        // Fin de preparación del formulario de edición de hotel
        return "gestion/hotel-form";
    }
    // Editar habitación existente
    @PostMapping("/hoteles/{id}")
    public String updateHotel(@PathVariable int id,@Valid @ModelAttribute("hotelForm") HotelForm form,BindingResult result, Principal principal, Model model) {

        // Comprobar si el usuario puede gestionar el hotel
        if (result.hasErrors()) {
            model.addAttribute("action", "/gestion/hoteles/" + id);
            return "gestion/hotel-form";
        }
        // Actualizar hotel existente
        hotelService.update(principal.getName(), id, form);
        // Redirigir a la lista de hoteles gestionables
        return "redirect:/gestion/hoteles";
    }

    // HABITACIONES
    // Listar habitaciones de un hotel gestionable por el usuario
    @GetMapping("/hoteles/{hotelId}/habitaciones")
    public String rooms(@PathVariable int hotelId, Principal principal, Model model) {
        // Comprobar si el usuario puede gestionar el hotel
        model.addAttribute("hotel", hotelService.getById(hotelId)); //
        model.addAttribute("rooms", roomService.findByHotel(principal.getName(), hotelId));
        return "gestion/habitaciones";
    }

    // Crear nueva habitación
    @GetMapping("/hoteles/{hotelId}/habitaciones/nueva")
    public String newRoom(@PathVariable int hotelId, Principal principal, Model model) {
        // Comprobar si el usuario puede gestionar el hotel
        hotelService.checkCanManage(principal.getName(), hotelId);
        // Preparar formulario para nueva habitación
        model.addAttribute("roomForm", new RoomForm());
        model.addAttribute("action", "/gestion/hoteles/" + hotelId + "/habitaciones");
        model.addAttribute("hotelId", hotelId);
        return "gestion/habitacion-form";
    }

    // Crear nueva habitación (POST)
    @PostMapping("/hoteles/{hotelId}/habitaciones")
    public String createRoom(@PathVariable int hotelId,@Valid @ModelAttribute("roomForm") RoomForm form,BindingResult result, Principal principal, Model model) {
        // Acción del formulario
        String action;
        // el hotel sale de la URL, no de un campo del formulario
        form.setHotelId(hotelId);   
        // Preparar la acción del formulario
        action = "/gestion/hoteles/" + hotelId + "/habitaciones";
        
        if (!result.hasErrors()) {
            try {
                // Intentar crear la habitación
                roomService.create(principal.getName(), form);
                return "redirect:" + action;
            } catch (ConflictException e) {
                result.rejectValue("number", "number.duplicate", e.getMessage());
            }
        }
        // Si hay errores de validación, volver a mostrar el formulario con los errores
        model.addAttribute("action", action);
        // Añadir el hotelId al modelo para que la vista lo pueda usar
        model.addAttribute("hotelId", hotelId);
        return "gestion/habitacion-form";
    }
    // Editar habitación existente
    @GetMapping("/habitaciones/{id}/editar")
    public String editRoom(@PathVariable int id, Principal principal, Model model) {
        // Comprobar si el usuario puede gestionar la habitación
        Room r = roomService.getForManagement(principal.getName(), id);
        // Rellenar formulario con los datos actuales de la habitación
        // para que el usuario pueda editarlos
        RoomForm form = new RoomForm();
        // Copiar los datos de la habitación al formulario
        form.setHotelId(r.getHotelId());
        form.setNumber(r.getNumber());
        form.setType(r.getType());
        form.setMaxCapacity(r.getMaxCapacity());
        form.setPricePerNight(r.getPricePerNight());
        form.setDescription(r.getDescription());
        // Añadir el formulario al modelo para que la vista lo pueda usar
        model.addAttribute("roomForm", form);
        model.addAttribute("action", "/gestion/habitaciones/" + id);
        model.addAttribute("hotelId", r.getHotelId());
        return "gestion/habitacion-form";
    }
    // Actualizar habitación existente (POST)
    @PostMapping("/habitaciones/{id}")
    public String updateRoom(@PathVariable int id,@Valid @ModelAttribute("roomForm") RoomForm form,BindingResult result, Principal principal, Model model) {
        
        // Comprobar si el usuario puede gestionar la habitación actual
        Room current = roomService.getForManagement(principal.getName(), id);
        // Intentar actualizar la habitación si no hay errores de validación
        if (!result.hasErrors()) {
            try {
                // Actualizar la habitación con los datos del formulario
                roomService.update(principal.getName(), id, form);
                return "redirect:/gestion/hoteles/" + current.getHotelId() + "/habitaciones";
            } catch (ConflictException e) {
                result.rejectValue("number", "number.duplicate", e.getMessage());
            }
        }
        // Si hay errores de validación, volver a mostrar el formulario con los errores
        model.addAttribute("action", "/gestion/habitaciones/" + id);
        // Añadir el hotelId al modelo para que la vista lo pueda usar
        model.addAttribute("hotelId", current.getHotelId());
        return "gestion/habitacion-form";
    }
    // Retirar habitación existente
    @PostMapping("/habitaciones/{id}/retirar")
    public String retireRoom(@PathVariable int id, Principal principal, RedirectAttributes redirect) {
        Room room;
        // comprobar si el usuario puede gestionar la habitación actual
        room = roomService.getForManagement(principal.getName(), id);
        try {
            // Intentar retirar la habitación
            roomService.retire(principal.getName(), id);
            // Añadir mensaje de éxito a los atributos de redirección
            redirect.addFlashAttribute("success", "Habitación retirada");
        } catch (ConflictException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/gestion/hoteles/" + room.getHotelId() + "/habitaciones";
    }

    @PostMapping("/habitaciones/{id}/reactivar")
    public String reactivateRoom(@PathVariable int id, Principal principal, RedirectAttributes redirect) {
        Room room;
        // Comprobar si el usuario puede gestionar la habitación actual
        room = roomService.getForManagement(principal.getName(), id);
        // Intentar reactivar la habitación
        try {
            roomService.reactivate(principal.getName(), id);
            redirect.addFlashAttribute("success", "Habitación reactivada");
        } catch (ConflictException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/gestion/hoteles/" + room.getHotelId() + "/habitaciones";
    }
}