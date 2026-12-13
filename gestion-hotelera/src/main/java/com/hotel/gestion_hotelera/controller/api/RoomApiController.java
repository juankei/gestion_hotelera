package com.hotel.gestion_hotelera.controller.api;

import com.hotel.gestion_hotelera.dto.RoomForm;
import com.hotel.gestion_hotelera.dto.RoomResult;
import com.hotel.gestion_hotelera.dto.RoomSearchForm;
import com.hotel.gestion_hotelera.model.Room;
import com.hotel.gestion_hotelera.services.CatalogService;
import com.hotel.gestion_hotelera.services.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomApiController {

    private final RoomService roomService;
    private final CatalogService catalogService;

    public RoomApiController(RoomService roomService, CatalogService catalogService) {
        this.roomService = roomService;
        this.catalogService = catalogService;
    }

    // GET /api/rooms?hotelId=1&maxPrice=100  
    @GetMapping
    public List<RoomResult> search(@ModelAttribute RoomSearchForm filters) {
        return catalogService.search(filters);
    }

    // GET /api/rooms/{id} 
    @GetMapping("/{id}")
    public RoomResult get(@PathVariable int id) {
        return catalogService.getVisibleRoom(id);
    }

    // POST /api/rooms  
    @PostMapping
    public ResponseEntity<Room> create(@Valid @RequestBody RoomForm form, Principal principal) {
        Room created = roomService.create(principal.getName(), form);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/rooms/{id}
    @PutMapping("/{id}")
    public Room update(@PathVariable int id, @Valid @RequestBody RoomForm form,
                       Principal principal) {
        return roomService.update(principal.getName(), id, form);
    }

    // DELETE /api/rooms/{id}  
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> retire(@PathVariable int id, Principal principal) {
        roomService.retire(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }
}