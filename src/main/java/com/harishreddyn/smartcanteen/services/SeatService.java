package com.harishreddyn.smartcanteen.services;

import com.harishreddyn.smartcanteen.models.Seat;
import com.harishreddyn.smartcanteen.repositories.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SeatService {

    @Autowired
    private SeatRepository seatRepository;

    @PostConstruct
    public void initializeSeats() {
        if (seatRepository.count() == 0) {
            String[] rows = {"A","B","C","D","E","F","G","H"};
            int seatsPerRow = 7;

            for (String row : rows) {
                for (int col = 1; col <= seatsPerRow; col++) {
                    Seat seat = new Seat();
                    seat.setSeatNumber(row + col);
                    seat.setRow(row);
                    seat.setColumn(col);
                    seat.setStatus("available");
                    seatRepository.save(seat);
                }
            }
            System.out.println("✅ 56 seats initialized!");
        }
    }

    public List<Seat> getAllSeats() {
        return seatRepository.findAll();
    }

    public Map<String, Object> getSeatStats() {
        long totalSeats = seatRepository.count();
        long occupiedSeats = seatRepository.countByStatus("occupied");
        long availableSeats = totalSeats - occupiedSeats;

        double occupancyRate = ((double) occupiedSeats / totalSeats) * 100;

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSeats", totalSeats);
        stats.put("occupiedSeats", occupiedSeats);
        stats.put("availableSeats", availableSeats);
        stats.put(
                "occupancyRate",
                String.format("%.1f", occupancyRate)
        );
        return stats;
    }

    public Map<String, Object> assignSeat(
            String customerName,
            String customerEmail,
            Integer orderToken
    ) {
        Seat seat = seatRepository
                .findFirstByStatus("available")
                .orElseThrow(() ->
                        new RuntimeException("No seats available")
                );

        seat.setStatus("occupied");
        seat.setCustomerName(customerName);
        seat.setCustomerEmail(customerEmail);
        seat.setOrderToken(orderToken);
        seat.setOccupiedAt(LocalDateTime.now());
        seatRepository.save(seat);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Seat assigned successfully");
        response.put("seat", seat);
        return response;
    }

    public Map<String, Object> releaseSeat(String seatNumber) {
        Seat seat = seatRepository
                .findBySeatNumber(seatNumber)
                .orElseThrow(() ->
                        new RuntimeException("Seat not found")
                );

        seat.setStatus("available");
        seat.setCustomerName(null);
        seat.setCustomerEmail(null);
        seat.setOrderToken(null);
        seat.setReleasedAt(LocalDateTime.now());
        seatRepository.save(seat);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Seat released");
        response.put("seat", seat);
        return response;
    }
}