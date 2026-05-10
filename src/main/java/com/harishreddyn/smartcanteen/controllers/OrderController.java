package com.harishreddyn.smartcanteen.controllers;

import com.harishreddyn.smartcanteen.dto.CreateOrderRequest;
import com.harishreddyn.smartcanteen.models.Order;
import com.harishreddyn.smartcanteen.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/create")
    public ResponseEntity<?> createOrder(
            @RequestBody CreateOrderRequest request
    ) {
        try {
            Map<String, Object> response = orderService.createOrder(
                    request.getUserName(),
                    request.getUserEmail(),
                    request.getItems(),
                    request.getTotal()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/stats/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(orderService.getDashboardStats());
    }

    @GetMapping("/{token}")
    public ResponseEntity<?> getOrderByToken(
            @PathVariable Integer token
    ) {
        try {
            return ResponseEntity.ok(
                    orderService.getOrderByToken(token)
            );
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{token}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Integer token,
            @RequestBody Map<String, String> body
    ) {
        try {
            Order updated = orderService.updateOrderStatus(
                    token,
                    body.get("status")
            );
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}