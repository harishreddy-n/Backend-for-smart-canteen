package com.harishreddyn.smartcanteen.dto;

import lombok.Data;

@Data
public class AssignSeatRequest {
    private String customerName;
    private String customerEmail;
    private Integer orderToken;
}