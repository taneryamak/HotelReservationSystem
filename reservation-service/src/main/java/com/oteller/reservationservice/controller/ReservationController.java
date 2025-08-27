package com.oteller.reservationservice.controller;

import com.oteller.common.dto.ApiResponse;
import com.oteller.reservationservice.dto.CreateReservationRequest;
import com.oteller.reservationservice.dto.ReservationDto;
import com.oteller.reservationservice.entity.Reservation;
import com.oteller.reservationservice.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {
    
    private final ReservationService reservationService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<ReservationDto>> createReservation(
            @Valid @RequestBody CreateReservationRequest request,
            @RequestHeader("X-User-Id") String userId) {
        ReservationDto reservation = reservationService.createReservation(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Reservation created successfully", reservation));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReservationDto>> getReservationById(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") String userId) {
        ReservationDto reservation = reservationService.getReservationById(id, userId);
        return ResponseEntity.ok(ApiResponse.success(reservation));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ReservationDto>>> getUserReservations(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(required = false) Reservation.ReservationStatus status,
            @RequestParam(required = false) Long hotelId,
            Pageable pageable) {
        Page<ReservationDto> reservations = reservationService.getUserReservations(userId, status, hotelId, pageable);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }
    
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<ReservationDto>> cancelReservation(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") String userId) {
        ReservationDto reservation = reservationService.cancelReservation(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Reservation cancelled successfully", reservation));
    }
    
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Reservation service is running"));
    }
}
