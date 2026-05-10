package com.harishreddyn.smartcanteen.services;

import com.harishreddyn.smartcanteen.models.Order;
import com.harishreddyn.smartcanteen.models.OrderItem;
import com.harishreddyn.smartcanteen.models.Seat;
import com.harishreddyn.smartcanteen.repositories.OrderRepository;
import com.harishreddyn.smartcanteen.repositories.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private SeatRepository seatRepository;
    private static int lastToken = 100;

    private String generateOrderCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int index = (int)(Math.random() * chars.length());
            code.append(chars.charAt(index));
        }
        return code.toString();
    }

    public Map<String, Object> createOrder(
            String userName,
            String userEmail,
            List<OrderItem> items,
            Double total
    ) {
        lastToken++;
        String orderCode = generateOrderCode();

        Order order = new Order();
        order.setUserName(userName);
        order.setUserEmail(userEmail);
        order.setItems(items);
        order.setTotal(total);
        order.setToken(lastToken);
        order.setCode(orderCode);
        order.setStatus("Received");

        orderRepository.save(order);

        Seat assignedSeat = null;
        var availableSeat = seatRepository.findFirstByStatus("available");

        if (availableSeat.isPresent()) {
            Seat seat = availableSeat.get();
            seat.setStatus("occupied");
            seat.setCustomerName(userName);
            seat.setCustomerEmail(userEmail);
            seat.setOrderToken(lastToken);
            seat.setOccupiedAt(java.time.LocalDateTime.now());
            seatRepository.save(seat);
            assignedSeat = seat;
        }

        Map<String, Object> response = new HashMap<>();
        response.put("token", order.getToken());
        response.put("code", order.getCode());
        response.put("seat", assignedSeat);
        response.put("message", "Order created successfully");
        return response;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public Order getOrderByToken(Integer token) {
        return orderRepository.findByToken(token)
                .orElseThrow(() ->
                        new RuntimeException("Order not found")
                );
    }

    public Order updateOrderStatus(Integer token, String status) {
        Order order = orderRepository.findByToken(token)
                .orElseThrow(() ->
                        new RuntimeException("Order not found")
                );

        order.setStatus(status);
        return orderRepository.save(order);
    }

    public Map<String, Object> getDashboardStats() {
        List<Order> orders = orderRepository.findAll();

        double totalRevenue = orders.stream()
                .mapToDouble(Order::getTotal)
                .sum();
        Map<String, Object> response = new HashMap<>();
        response.put("totalRevenue", totalRevenue);
        response.put("totalOrders", orders.size());
        response.put("recentOrders",
                orders.stream()
                        .sorted((a, b) -> b.getCreatedAt()
                                .compareTo(a.getCreatedAt()))
                        .limit(10)
                        .toList()
        );
        return response;
    }
}