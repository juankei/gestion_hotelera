package com.hotel.gestion_hotelera.controller.api;

import com.hotel.gestion_hotelera.dto.ReservationRequest;
import com.hotel.gestion_hotelera.dto.ReservationResponse;
import com.hotel.gestion_hotelera.model.Reservation;
import com.hotel.gestion_hotelera.services.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationApiController {

    private final ReservationService reservationService;

    public ReservationApiController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // GET /api/reservations
    // Cliente: las suyas. Recepcionista: las de sus hoteles. Admin: todas.
    @GetMapping
    public List<ReservationResponse> list(Principal principal) {
        List<ReservationResponse> result = new ArrayList<>();
        for (Reservation r : reservationService.findForUser(principal.getName())) {
            result.add(new ReservationResponse(r));
        }
        return result;
    }

    // GET /api/reservations/{id}
    @GetMapping("/{id}")
    public ReservationResponse get(@PathVariable int id, Principal principal) {
        Reservation r = reservationService.getForUser(id, principal.getName());
        return new ReservationResponse(r);
    }

    // POST /api/reservations 
    @PostMapping
    public ResponseEntity<ReservationResponse> create(@RequestBody ReservationRequest request,
                                                      Principal principal) {
        Reservation r = reservationService.create(principal.getName(), request.getRoomId(),
                request.getCheckIn(), request.getCheckOut(), request.getGuests());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ReservationResponse(r));
    }

    // PUT /api/reservations/{id} 
    @PutMapping("/{id}")
    public ReservationResponse update(@PathVariable int id,
                                      @RequestBody ReservationRequest request,
                                      Principal principal) {
        Reservation r = reservationService.modifyDates(principal.getName(), id,
                request.getCheckIn(), request.getCheckOut());
        return new ReservationResponse(r);
    }

    // DELETE /api/reservations/{id} 
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable int id, Principal principal) {
        reservationService.cancel(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
