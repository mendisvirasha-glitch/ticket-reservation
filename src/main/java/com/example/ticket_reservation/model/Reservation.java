package com.example.ticket_reservation.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    private String id;

    private String reservationCode;
    private String customerUsername;
    private String eventId;
    private int seats;
    private double totalAmount;
    private ReservationStatus status;
    private LocalDateTime createdAt;
}