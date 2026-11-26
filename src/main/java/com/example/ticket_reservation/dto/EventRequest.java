package com.example.ticket_reservation.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank String name,
        String description,
        @NotBlank String venue,
        @Future LocalDateTime eventDate,
        @Min(1) int totalSeats,
        @PositiveOrZero double ticketPrice
) {}