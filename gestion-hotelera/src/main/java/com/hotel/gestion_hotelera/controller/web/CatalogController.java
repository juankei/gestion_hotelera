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
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.CookieValue;

import java.time.LocalDate;
import java.util.List;

@Controller
public class CatalogController {
    // Servicio de catálogo para buscar hoteles y habitaciones
    private final CatalogService catalogService;
    // Constructor del controlador que recibe el servicio de catálogo
    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }
    // Nombre de la cookie que almacena la vista seleccionada por el usuario
    private static final String VIEW_COOKIE = "catalogView";
    // Método para mostrar el catálogo de habitaciones con filtros y vista seleccionada por el usuario
    @GetMapping("/catalogo")
    public String catalog(@ModelAttribute("filters") RoomSearchForm filters,
                        BindingResult result,
                        @RequestParam(required = false) String vista,
                        @CookieValue(name = VIEW_COOKIE, defaultValue = "list") String savedView,
                        HttpServletResponse response,
                        Model model) {

        // Vista guardada en la cookie (si el valor no es válido, se usa la lista)
        String view = "list";
        // Comprobar si la vista guardada en la cookie es válida
        if (isValidView(savedView)) {
            view = savedView;
        }

        // Si el usuario ha elegido una vista nueva, se guarda en la cookie para futuras visitas
        if (vista != null && isValidView(vista)) {
            view = vista;
            Cookie cookie = new Cookie(VIEW_COOKIE, view);
            cookie.setPath("/");
            cookie.setMaxAge(60 * 60 * 24 * 30);    
            cookie.setHttpOnly(true);                
            cookie.setAttribute("SameSite", "Lax");  
            response.addCookie(cookie);
        }
        model.addAttribute("view", view);

        // buscar habitaciones según los filtros
        model.addAttribute("hotels", catalogService.findActiveHotels());
        model.addAttribute("rooms", List.of());
        // Inicializar la lista de habitaciones como vacía antes de realizar la búsqueda
        // Si hay errores en los filtros, se muestra un mensaje y se retorna la vista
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

    // Solo se aceptan estos dos valores
    private boolean isValidView(String value) {
        return "list".equals(value) || "grid".equals(value);
    }
        // Mostrar el detalle de una habitación específica
        @GetMapping("/habitaciones/{id}")
        public String detail(@PathVariable int id,@RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                            @RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                            @RequestParam(required = false) Integer guests,
                            Model model) {
            // Mostrar el detalle de la habitación específica
            model.addAttribute("result", catalogService.getVisibleRoom(id));
            model.addAttribute("checkIn", checkIn);
            model.addAttribute("checkOut", checkOut);
            model.addAttribute("guests", guests);
            return "habitacion";
        }
    }