package com.harishreddyn.smartcanteen.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "seats")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String seatNumber;
    private String row;
    @Column(name = "col")
    private Integer column;
    private String status = "available";
    private String customerName;
    private String customerEmail;
    private Integer orderToken;
    private LocalDateTime occupiedAt;
    private LocalDateTime releasedAt;
}