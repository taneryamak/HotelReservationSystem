package com.oteller.reservationservice.entity;

import com.oteller.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "reservations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation extends BaseEntity {
    
    @Column(name = "hotel_id", nullable = false)
    private Long hotelId;
    
    @Column(name = "room_id", nullable = false)
    private Long roomId;
    
    @Column(name = "guest_name", nullable = false, columnDefinition = "TEXT")
    private String guestName;

    @Column(name = "guest_email", nullable = false, columnDefinition = "TEXT")
    private String guestEmail;

    @Column(name = "guest_phone", columnDefinition = "TEXT")
    private String guestPhone;
    
    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;
    
    @Column(name = "check_out_date", nullable = false)
    private LocalDate checkOutDate;
    
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;
    
    @Column(name = "special_requests", columnDefinition = "TEXT")
    private String specialRequests;
    
    @Column(name = "user_id", nullable = false, columnDefinition = "TEXT")
    private String userId; // From JWT token
    
    public enum ReservationStatus {
        PENDING, CONFIRMED, CANCELLED, COMPLETED
    }
}
