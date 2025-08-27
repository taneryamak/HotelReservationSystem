package com.oteller.reservationservice.dto;

import com.oteller.reservationservice.entity.Reservation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationDto {
    
    private Long id;
    private Long hotelId;
    private Long roomId;
    private String guestName;
    private String guestEmail;
    private String guestPhone;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private BigDecimal totalPrice;
    private Reservation.ReservationStatus status;
    private String specialRequests;
    private String userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields from external services
    private String hotelName;
    private String roomNumber;
}
