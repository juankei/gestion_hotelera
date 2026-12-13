package com.hotel.gestion_hotelera.controller.web;

import com.hotel.gestion_hotelera.dto.ReservationDatesForm;
import com.hotel.gestion_hotelera.dto.ReservationForm;
import com.hotel.gestion_hotelera.dto.RoomResult;
import com.hotel.gestion_hotelera.exception.ConflictException;
import com.hotel.gestion_hotelera.exception.ForbiddenOperationException;
import com.hotel.gestion_hotelera.exception.InvalidDataException;
import com.hotel.gestion_hotelera.exception.ResourceNotFoundException;
import com.hotel.gestion_hotelera.model.Reservation;
import com.hotel.gestion_hotelera.services.CatalogService;
import com.hotel.gestion_hotelera.services.HotelService;
import com.hotel.gestion_hotelera.services.ReservationService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/reservas")
public class ReservationController {
    // Controlador para la gestión de reservas de los usuarios
    private final ReservationService reservationService;
    // Servicios necesarios para la gestión de reservas, catálogo y hoteles
    private final CatalogService catalogService;
    // Servicio necesario para la gestión de hoteles
    private final HotelService hotelService;
    // Constructor del controlador que inyecta los servicios necesarios
    public ReservationController(ReservationService reservationService,
                                 CatalogService catalogService,
                                 HotelService hotelService) {
        this.reservationService = reservationService;
        this.catalogService = catalogService;
        this.hotelService = hotelService;
    }

    // Listado de reservas: cada rol ve lo que le corresponde
    @GetMapping
    public String list(Principal principal, Model model) {
        List<Reservation> reservations;
        // Obtener las reservas del usuario actual
        reservations = reservationService.findForUser(principal.getName());
        // Obtener los nombres de los hoteles correspondientes a las reservas
        Map<Integer, String> hotelNames = new HashMap<>();
        // Recorrer las reservas y obtener los nombres de los hoteles
        for (Reservation r : reservations) {
            int hotelId;
            // Obtener el ID del hotel de la habitación de la reserva
            hotelId = r.getRoom().getHotelId();
            // Comprobar si ya se ha obtenido el nombre del hotel
            if (!hotelNames.containsKey(hotelId)) {
                // Obtener el nombre del hotel y añadirlo al mapa
                hotelNames.put(hotelId, hotelService.getById(hotelId).getName());
            }
        }
        // Añadir los nombres de los hoteles al modelo para que la vista los pueda usar
        model.addAttribute("reservations", reservations);
        // Añadir los nombres de los hoteles al modelo para que la vista los pueda usar
        model.addAttribute("hotelNames", hotelNames);
        return "reservas";
    }

    // Formulario de nueva reserva, precargado desde el detalle de la habitación
    @GetMapping("/nueva")
    public String newForm(@RequestParam int roomId,
                          @RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                          @RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                          @RequestParam(required = false) Integer guests,
                          Model model,
                          RedirectAttributes redirect) {

        RoomResult room;
        // Intentar obtener la información de la habitación y precargar el formulario
        try {
            room = catalogService.getVisibleRoom(roomId);
            ReservationForm form = new ReservationForm();
            // Precargar los datos de la reserva en el formulario
            form.setRoomId(roomId);
            form.setCheckIn(checkIn);
            form.setCheckOut(checkOut);
            form.setGuests(guests == null || guests < 1 ? 1 : guests);

            // Añadir el formulario y la información de la habitación al modelo
            model.addAttribute("reservationForm", form);
            model.addAttribute("roomResult", room);
            // Devolver la vista del formulario de reserva
            return "reserva-form";
        } catch (ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/catalogo";
        }
    }

    // Crear la reserva
    @PostMapping
    public String create(@Valid @ModelAttribute("reservationForm") ReservationForm form, BindingResult result,Principal principal,Model model,RedirectAttributes redirect) {
        
        if (!result.hasErrors()) {
            try {
                Reservation reservation;
                // Crear la reserva con los datos del formulario
                reservation = reservationService.create(
                        principal.getName(),
                        form.getRoomId(),
                        form.getCheckIn(),
                        form.getCheckOut(),
                        form.getGuests());
                // Redirigir a la página de detalle de la reserva
                redirect.addFlashAttribute("success","Reserva creada. Estado: pendiente de confirmación.");
                // Redirigir a la página de detalle de la reserva
                return "redirect:/reservas/" + reservation.getId();
            } catch (InvalidDataException | ConflictException | ForbiddenOperationException e) {
                result.reject("reserva.error", e.getMessage());
            } catch (ResourceNotFoundException e) {
                redirect.addFlashAttribute("error", e.getMessage());
                return "redirect:/catalogo";
            }
        }

        try {
            // Añadir la información de la habitación al modelo para volver a mostrar el formulario
            model.addAttribute("roomResult", catalogService.getVisibleRoom(form.getRoomId()));
        } catch (ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/catalogo";
        }
        return "reserva-form";
    }

    // Detalle de una reserva
    @GetMapping("/{id}")
    public String detail(@PathVariable int id,Principal principal,Model model,RedirectAttributes redirect) {
        
        try {
            Reservation reservation;
            // Obtener la reserva para el usuario actual
            reservation = reservationService.getForUser(id, principal.getName());
            // Añadir la reserva al modelo para la vista
            model.addAttribute("reservation", reservation);
            // Añadir la información del hotel al modelo para la vista
            model.addAttribute("hotel", hotelService.getById(reservation.getRoom().getHotelId()));
            // Añadir el formulario de fechas al modelo para la vista
            model.addAttribute("datesForm", datesFormOf(reservation));
            return "reserva";
        } catch (ForbiddenOperationException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/reservas";
        }
    }
    // Confirmar una reserva
    @PostMapping("/{id}/confirmar")
    public String confirm(@PathVariable int id, Principal principal, RedirectAttributes redirect) {
        try {
            // Confirmar la reserva para el usuario actual
            reservationService.confirm(principal.getName(), id);
            redirect.addFlashAttribute("success", "Reserva confirmada");
        } catch (ConflictException | ForbiddenOperationException
                 | InvalidDataException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas/" + id;
    }

    @PostMapping("/{id}/finalizar")
    public String finish(@PathVariable int id, Principal principal, RedirectAttributes redirect) {
        try {
            // Finalizar la reserva para el usuario actual
            reservationService.finish(principal.getName(), id);
            redirect.addFlashAttribute("success", "Reserva finalizada");
        } catch (ConflictException | ForbiddenOperationException
                 | InvalidDataException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas/" + id;
    }

    @PostMapping("/{id}/cancelar")
    public String cancel(@PathVariable int id, Principal principal, RedirectAttributes redirect) {
        try {
            // Cancelar la reserva para el usuario actual
            reservationService.cancel(principal.getName(), id);
            redirect.addFlashAttribute("success", "Reserva cancelada");
        } catch (ConflictException | ForbiddenOperationException
                 | InvalidDataException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas/" + id;
    }

    // Cambiar las fechas de una reserva pendiente o confirmada
    @PostMapping("/{id}/fechas")
    public String changeDates(@PathVariable int id,
                              @Valid @ModelAttribute("datesForm") ReservationDatesForm form,
                              BindingResult result,
                              Principal principal,
                              Model model,
                              RedirectAttributes redirect) {

        // Aviso claro si la salida no es posterior a la entrada 
        // Comprobar que la fecha de salida es posterior a la fecha de entrada
        if (form.getCheckIn() != null && form.getCheckOut() != null && !form.getCheckOut().isAfter(form.getCheckIn())) {
            result.reject("fechas.incoherentes",
                    "Fechas incoherentes: la fecha de salida debe ser posterior a la fecha de entrada.");
        }
        // Si no hay errores, intentar modificar las fechas
        if (!result.hasErrors()) {
            try {
                // Modificar las fechas de la reserva para el usuario actual
                reservationService.modifyDates(principal.getName(), id, form.getCheckIn(), form.getCheckOut());
                // Indicar éxito al usuario
                redirect.addFlashAttribute("success", "Fechas actualizadas correctamente");
                return "redirect:/reservas/" + id;
            } catch (InvalidDataException | ConflictException | ForbiddenOperationException e) {
                result.reject("reserva.error", e.getMessage());
            } catch (ResourceNotFoundException e) {
                redirect.addFlashAttribute("error", e.getMessage());
                return "redirect:/reservas";
            }
        }

        // Volver a mostrar el detalle con el aviso 
        try {
            Reservation reservation;
            // Obtener la reserva para el usuario actual
            reservation = reservationService.getForUser(id, principal.getName());
            // Añadir el formulario de fechas a la vista
            model.addAttribute("reservation", reservation);
            // Añadir el formulario de fechas a la vista
            model.addAttribute("hotel", hotelService.getById(reservation.getRoom().getHotelId()));
        } catch (ForbiddenOperationException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/reservas";
        }
        return "reserva";
    }
    // Crear un formulario de fechas a partir de una reserva
    private ReservationDatesForm datesFormOf(Reservation reservation) {
        ReservationDatesForm form = new ReservationDatesForm(); 
        form.setCheckIn(reservation.getCheckIn());
        form.setCheckOut(reservation.getCheckOut());
        return form;
    }
}
