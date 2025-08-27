package com.oteller.reservationservice.service;

import com.oteller.common.event.ReservationEvent;
import com.oteller.common.exception.BusinessException;
import com.oteller.common.exception.ResourceNotFoundException;
import com.oteller.reservationservice.client.HotelServiceClient;
import com.oteller.reservationservice.client.RoomServiceClient;
import com.oteller.reservationservice.dto.CreateReservationRequest;
import com.oteller.reservationservice.dto.ReservationDto;
import com.oteller.reservationservice.dto.RoomDto;
import com.oteller.reservationservice.entity.Reservation;
import com.oteller.reservationservice.mapper.ReservationMapper;
import com.oteller.reservationservice.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final HotelServiceClient hotelServiceClient;
    private final RoomServiceClient roomServiceClient;
    private final KafkaTemplate<String, ReservationEvent> kafkaTemplate;
    
    @Transactional
    public ReservationDto createReservation(CreateReservationRequest request, String userId) {
        log.info("Creating reservation for user: {}, room: {}", userId, request.getRoomId());
        
        // Validate room exists and is available
        RoomDto room = roomServiceClient.getRoomById(request.getRoomId()).getData();
        if (!room.isAvailable()) {
            throw new BusinessException("Room is not available", HttpStatus.CONFLICT);
        }
        
        // Check for conflicting reservations with pessimistic locking
        List<Reservation> conflictingReservations = reservationRepository.findConflictingReservations(
                request.getRoomId(), request.getCheckInDate(), request.getCheckOutDate());
        
        if (!conflictingReservations.isEmpty()) {
            throw new BusinessException("Room is already reserved for the selected dates", HttpStatus.CONFLICT);
        }
        
        // Calculate total price
        long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        BigDecimal totalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
        
        // Create reservation
        Reservation reservation = reservationMapper.toEntity(request);
        reservation.setUserId(userId);
        reservation.setTotalPrice(totalPrice);
        reservation.setStatus(Reservation.ReservationStatus.CONFIRMED);
        
        reservation = reservationRepository.save(reservation);
        
        // Send event to Kafka
        ReservationEvent event = ReservationEvent.builder()
                .reservationId(reservation.getId())
                .hotelId(reservation.getHotelId())
                .roomId(reservation.getRoomId())
                .guestName(reservation.getGuestName())
                .checkInDate(reservation.getCheckInDate())
                .checkOutDate(reservation.getCheckOutDate())
                .eventTime(LocalDateTime.now())
                .eventType("CREATED")
                .build();
                
        kafkaTemplate.send("reservation-events", event);
        
        log.info("Reservation created successfully with ID: {}", reservation.getId());
        return reservationMapper.toDto(reservation);
    }
    
    public ReservationDto getReservationById(Long id, String userId) {
        log.info("Fetching reservation with ID: {} for user: {}", id, userId);
        
        Reservation reservation = reservationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));
                
        return reservationMapper.toDto(reservation);
    }
    
    public Page<ReservationDto> getUserReservations(String userId, Reservation.ReservationStatus status, 
                                                   Long hotelId, Pageable pageable) {
        log.info("Fetching reservations for user: {}", userId);
        
        Page<Reservation> reservations = reservationRepository.findUserReservationsWithFilters(
                userId, status, hotelId, pageable);
        return reservations.map(reservationMapper::toDto);
    }
    
    @Transactional
    public ReservationDto cancelReservation(Long id, String userId) {
        log.info("Cancelling reservation with ID: {} for user: {}", id, userId);
        
        Reservation reservation = reservationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));
        
        if (reservation.getStatus() == Reservation.ReservationStatus.CANCELLED) {
            throw new BusinessException("Reservation is already cancelled", HttpStatus.BAD_REQUEST);
        }
        
        if (reservation.getStatus() == Reservation.ReservationStatus.COMPLETED) {
            throw new BusinessException("Cannot cancel completed reservation", HttpStatus.BAD_REQUEST);
        }
        
        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        reservation = reservationRepository.save(reservation);
        
        // Send cancellation event to Kafka
        ReservationEvent event = ReservationEvent.builder()
                .reservationId(reservation.getId())
                .hotelId(reservation.getHotelId())
                .roomId(reservation.getRoomId())
                .guestName(reservation.getGuestName())
                .checkInDate(reservation.getCheckInDate())
                .checkOutDate(reservation.getCheckOutDate())
                .eventTime(LocalDateTime.now())
                .eventType("CANCELLED")
                .build();
                
        kafkaTemplate.send("reservation-events", event);
        
        log.info("Reservation cancelled successfully: {}", reservation.getId());
        return reservationMapper.toDto(reservation);
    }
}
