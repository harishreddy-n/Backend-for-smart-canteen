package com.harishreddyn.smartcanteen.repositories;

import com.harishreddyn.smartcanteen.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByToken(Integer token);
    List<Order> findAllByOrderByCreatedAtDesc();
    List<Order> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    Long countByCreatedAtGreaterThanEqual(LocalDateTime date);
}