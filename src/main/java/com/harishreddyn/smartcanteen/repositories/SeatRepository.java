// SeatRepository.java
package com.harishreddyn.smartcanteen.repositories;

import com.harishreddyn.smartcanteen.models.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    Optional<Seat> findFirstByStatus(String status);
    Optional<Seat> findBySeatNumber(String seatNumber);
    Long countByStatus(String status);
}