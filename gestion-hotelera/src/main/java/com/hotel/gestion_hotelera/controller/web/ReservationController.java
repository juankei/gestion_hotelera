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
        List<Reservation> reservations = reservationService.findForUser(principal.getName());
        Map<Integer, String> hotelNames = new HashMap<>();
        for (Reservation r : reservations) {
            int hotelId = r.getRoom().getHotelId();
            if (!hotelNames.containsKey(hotelId)) {
                hotelNames.put(hotelId, hotelService.getById(hotelId).getName());
            }
        }
        model.addAttribute("reservations", reservations);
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
        try {
            RoomResult room = catalogService.getVisibleRoom(roomId);
            ReservationForm form = new ReservationForm();
            form.setRoomId(roomId);
            form.setCheckIn(checkIn);
            form.setCheckOut(checkOut);
            form.setGuests(guests == null || guests < 1 ? 1 : guests);

            model.addAttribute("reservationForm", form);
            model.addAttribute("roomResult", room);
            return "reserva-form";
        } catch (ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/catalogo";
        }
    }

    // Crear la reserva
    @PostMapping
    public String create(@Valid @ModelAttribute("reservationForm") ReservationForm form,
                         BindingResult result,
                         Principal principal,
                         Model model,
                         RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                Reservation reservation = reservationService.create(
                        principal.getName(),
                        form.getRoomId(),
                        form.getCheckIn(),
                        form.getCheckOut(),
                        form.getGuests());
                redirect.addFlashAttribute("success",
                        "Reserva creada. Estado: pendiente de confirmación.");
                return "redirect:/reservas/" + reservation.getId();
            } catch (InvalidDataException | ConflictException | ForbiddenOperationException e) {
                result.reject("reserva.error", e.getMessage());
            } catch (ResourceNotFoundException e) {
                redirect.addFlashAttribute("error", e.getMessage());
                return "redirect:/catalogo";
            }
        }

        try {
            model.addAttribute("roomResult", catalogService.getVisibleRoom(form.getRoomId()));
        } catch (ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/catalogo";
        }
        return "reserva-form";
    }

    // Detalle de una reserva
    @GetMapping("/{id}")
    public String detail(@PathVariable int id,
                         Principal principal,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            Reservation reservation = reservationService.getForUser(id, principal.getName());
            model.addAttribute("reservation", reservation);
            model.addAttribute("hotel", hotelService.getById(reservation.getRoom().getHotelId()));
            model.addAttribute("datesForm", datesFormOf(reservation));
            return "reserva";
        } catch (ForbiddenOperationException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/reservas";
        }
    }

    @PostMapping("/{id}/confirmar")
    public String confirm(@PathVariable int id, Principal principal, RedirectAttributes redirect) {
        try {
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
        if (form.getCheckIn() != null && form.getCheckOut() != null
                && !form.getCheckOut().isAfter(form.getCheckIn())) {
            result.reject("fechas.incoherentes",
                    "Fechas incoherentes: la fecha de salida debe ser posterior a la fecha de entrada.");
        }

        if (!result.hasErrors()) {
            try {
                reservationService.modifyDates(principal.getName(), id, form.getCheckIn(), form.getCheckOut());
                redirect.addFlashAttribute("success", "Fechas actualizadas correctamente");
                return "redirect:/reservas/" + id;
            } catch (InvalidDataException | ConflictException | ForbiddenOperationException e) {
                result.reject("reserva.error", e.getMessage());
            } catch (ResourceNotFoundException e) {
                redirect.addFlashAttribute("error", e.getMessage());
                return "redirect:/reservas";
            }
        }

        // Volver a mostrar el detalle con el aviso (incluye hotel para la vista)
        try {
            Reservation reservation = reservationService.getForUser(id, principal.getName());
            model.addAttribute("reservation", reservation);
            model.addAttribute("hotel", hotelService.getById(reservation.getRoom().getHotelId()));
        } catch (ForbiddenOperationException | ResourceNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/reservas";
        }
        return "reserva";
    }

    private ReservationDatesForm datesFormOf(Reservation reservation) {
        ReservationDatesForm form = new ReservationDatesForm();
        form.setCheckIn(reservation.getCheckIn());
        form.setCheckOut(reservation.getCheckOut());
        return form;
    }
}
