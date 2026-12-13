package com.hotel.gestion_hotelera.controller.api;

import com.hotel.gestion_hotelera.dto.HotelForm;
import com.hotel.gestion_hotelera.exception.ResourceNotFoundException;
import com.hotel.gestion_hotelera.model.Hotel;
import com.hotel.gestion_hotelera.services.CatalogService;
import com.hotel.gestion_hotelera.services.HotelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/hotels")
public class HotelApiController {

    private final HotelService hotelService;
    private final CatalogService catalogService;

    public HotelApiController(HotelService hotelService, CatalogService catalogService) {
        this.hotelService = hotelService;
        this.catalogService = catalogService;
    }

    // GET /api/hotels
    @GetMapping
    public List<Hotel> list() {
        return catalogService.findActiveHotels();
    }

    // GET /api/hotels/{id} 
    @GetMapping("/{id}")
    public Hotel get(@PathVariable int id) {
        Hotel hotel = hotelService.getById(id);
        if (!hotel.isActive()) {
            throw new ResourceNotFoundException("Hotel no encontrado");
        }
        return hotel;
    }

    // POST /api/hotels
    @PostMapping
    public ResponseEntity<Hotel> create(@Valid @RequestBody HotelForm form, Principal principal) {
        Hotel created = hotelService.create(principal.getName(), form);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    // PUT /api/hotels/{id} 
    @PutMapping("/{id}")
    public Hotel update(@PathVariable int id, @Valid @RequestBody HotelForm form,
                        Principal principal) {
        return hotelService.update(principal.getName(), id, form);
    }
    
}