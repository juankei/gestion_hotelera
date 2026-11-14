package com.hotel.gestion_hotelera.controller.web;

import com.hotel.gestion_hotelera.dto.RoomSearchForm;
import com.hotel.gestion_hotelera.exception.InvalidDataException;
import com.hotel.gestion_hotelera.services.CatalogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }
    // Mostrar el catálogo de habitaciones con filtros opcionales
    @GetMapping("/catalogo")
    public String catalog(@ModelAttribute("filters") RoomSearchForm filters,BindingResult result, Model model) {
        // Inicializar la lista de habitaciones como vacía
        model.addAttribute("hotels", catalogService.findActiveHotels());
        // Inicializar la lista de habitaciones como vacía
        model.addAttribute("rooms", List.of());

        if (result.hasErrors()) {
            model.addAttribute("error", "Algún filtro no es válido. Revisa las fechas y los números.");
            return "catalogo";
        }
        try {
            model.addAttribute("rooms", catalogService.search(filters));
        } catch (InvalidDataException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "catalogo";
    }
    // Mostrar el detalle de una habitación específica
    @GetMapping("/habitaciones/{id}")
    public String detail(@PathVariable int id,@RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                         @RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                         @RequestParam(required = false) Integer guests,
                         Model model) {
        model.addAttribute("result", catalogService.getVisibleRoom(id));
        model.addAttribute("checkIn", checkIn);
        model.addAttribute("checkOut", checkOut);
        model.addAttribute("guests", guests);
        return "habitacion";
    }
}