package com.harishreddyn.smartcanteen.dto;

import com.harishreddyn.smartcanteen.models.OrderItem;
import lombok.Data;
import java.util.List;

@Data
public class CreateOrderRequest {
    private String userName;
    private String userEmail;
    private List<OrderItem> items;
    private Double total;
}