package com.harishreddyn.smartcanteen.controllers;

import com.harishreddyn.smartcanteen.dto.AssignSeatRequest;
import com.harishreddyn.smartcanteen.models.Seat;
import com.harishreddyn.smartcanteen.services.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seats")
public class SeatController {

    @Autowired
    private SeatService seatService;

    @GetMapping("/all")
    public ResponseEntity<List<Seat>> getAllSeats() {
        return ResponseEntity.ok(seatService.getAllSeats());
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getSeatStats() {
        return ResponseEntity.ok(seatService.getSeatStats());
    }

    @PostMapping("/assign")
    public ResponseEntity<?> assignSeat(
            @RequestBody AssignSeatRequest request
    ) {
        try {
            Map<String, Object> response = seatService.assignSeat(
                    request.getCustomerName(),
                    request.getCustomerEmail(),
                    request.getOrderToken()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/release/{seatNumber}")
    public ResponseEntity<?> releaseSeat(
            @PathVariable String seatNumber
    ) {
        try {
            Map<String, Object> response =
                    seatService.releaseSeat(seatNumber);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}