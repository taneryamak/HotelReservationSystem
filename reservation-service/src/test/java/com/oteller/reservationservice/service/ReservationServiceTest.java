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
import com.oteller.common.dto.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private HotelServiceClient hotelServiceClient;

    @Mock
    private RoomServiceClient roomServiceClient;

    @Mock
    private KafkaTemplate<String, ReservationEvent> kafkaTemplate;

    @InjectMocks
    private ReservationService reservationService;

    private CreateReservationRequest createReservationRequest;
    private Reservation reservation;
    private ReservationDto reservationDto;
    private RoomDto roomDto;
    private ApiResponse<RoomDto> roomApiResponse;

    @BeforeEach
    void setUp() {
        createReservationRequest = new CreateReservationRequest();
        createReservationRequest.setHotelId(1L);
        createReservationRequest.setRoomId(1L);
        createReservationRequest.setGuestName("John Doe");
        createReservationRequest.setGuestEmail("john@example.com");
        createReservationRequest.setGuestPhone("+90 555 123 4567");
        createReservationRequest.setCheckInDate(LocalDate.now().plusDays(1));
        createReservationRequest.setCheckOutDate(LocalDate.now().plusDays(3));
        createReservationRequest.setSpecialRequests("Late check-in");

        roomDto = RoomDto.builder()
                .id(1L)
                .hotelId(1L)
                .roomNumber("101")
                .roomType("DELUXE")
                .capacity(2)
                .pricePerNight(BigDecimal.valueOf(500))
                .available(true)
                .build();

        roomApiResponse = ApiResponse.<RoomDto>builder()
                .success(true)
                .data(roomDto)
                .build();

        reservation = Reservation.builder()
                .hotelId(1L)
                .roomId(1L)
                .guestName("John Doe")
                .guestEmail("john@example.com")
                .guestPhone("+90 555 123 4567")
                .checkInDate(LocalDate.now().plusDays(1))
                .checkOutDate(LocalDate.now().plusDays(3))
                .totalPrice(BigDecimal.valueOf(1000))
                .status(Reservation.ReservationStatus.CONFIRMED)
                .specialRequests("Late check-in")
                .userId("testuser")
                .build();
        reservation.setId(1L); // Set id manually since it comes from BaseEntity

        reservationDto = ReservationDto.builder()
                .id(1L)
                .hotelId(1L)
                .roomId(1L)
                .guestName("John Doe")
                .guestEmail("john@example.com")
                .totalPrice(BigDecimal.valueOf(1000))
                .status(Reservation.ReservationStatus.CONFIRMED)
                .userId("testuser")
                .build();
    }

    @Test
    void createReservation_Success() {
        // Given
        when(roomServiceClient.getRoomById(anyLong())).thenReturn(roomApiResponse);
        when(reservationRepository.findConflictingReservations(anyLong(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());
        when(reservationMapper.toEntity(any(CreateReservationRequest.class))).thenReturn(reservation);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        when(reservationMapper.toDto(any(Reservation.class))).thenReturn(reservationDto);

        // When
        ReservationDto result = reservationService.createReservation(createReservationRequest, "testuser");

        // Then
        assertNotNull(result);
        assertEquals("John Doe", result.getGuestName());
        assertEquals(BigDecimal.valueOf(1000), result.getTotalPrice());
        assertEquals(Reservation.ReservationStatus.CONFIRMED, result.getStatus());

        verify(roomServiceClient).getRoomById(1L);
        verify(reservationRepository).findConflictingReservations(eq(1L), any(LocalDate.class), any(LocalDate.class));
        verify(reservationRepository).save(any(Reservation.class));
        verify(kafkaTemplate).send(eq("reservation-events"), any(ReservationEvent.class));
    }

    @Test
    void createReservation_RoomNotAvailable_ThrowsException() {
        // Given
        roomDto.setAvailable(false);
        when(roomServiceClient.getRoomById(anyLong())).thenReturn(roomApiResponse);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(createReservationRequest, "testuser"));

        assertEquals("Room is not available", exception.getMessage());
        verify(roomServiceClient).getRoomById(1L);
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void createReservation_ConflictingReservation_ThrowsException() {
        // Given
        when(roomServiceClient.getRoomById(anyLong())).thenReturn(roomApiResponse);
        when(reservationRepository.findConflictingReservations(anyLong(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.singletonList(reservation));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(createReservationRequest, "testuser"));

        assertEquals("Room is already reserved for the selected dates", exception.getMessage());
        verify(roomServiceClient).getRoomById(1L);
        verify(reservationRepository).findConflictingReservations(eq(1L), any(LocalDate.class), any(LocalDate.class));
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void getReservationById_Success() {
        // Given
        when(reservationRepository.findByIdAndUserId(anyLong(), anyString())).thenReturn(Optional.of(reservation));
        when(reservationMapper.toDto(any(Reservation.class))).thenReturn(reservationDto);

        // When
        ReservationDto result = reservationService.getReservationById(1L, "testuser");

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getGuestName());

        verify(reservationRepository).findByIdAndUserId(1L, "testuser");
        verify(reservationMapper).toDto(reservation);
    }

    @Test
    void getReservationById_NotFound_ThrowsException() {
        // Given
        when(reservationRepository.findByIdAndUserId(anyLong(), anyString())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> reservationService.getReservationById(1L, "testuser"));

        assertEquals("Reservation not found with id: '1'", exception.getMessage());
        verify(reservationRepository).findByIdAndUserId(1L, "testuser");
        verify(reservationMapper, never()).toDto(any(Reservation.class));
    }

    @Test
    void cancelReservation_Success() {
        // Given
        when(reservationRepository.findByIdAndUserId(anyLong(), anyString())).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        when(reservationMapper.toDto(any(Reservation.class))).thenReturn(reservationDto);

        // When
        ReservationDto result = reservationService.cancelReservation(1L, "testuser");

        // Then
        assertNotNull(result);
        verify(reservationRepository).findByIdAndUserId(1L, "testuser");
        verify(reservationRepository).save(reservation);
        verify(kafkaTemplate).send(eq("reservation-events"), any(ReservationEvent.class));
    }

    @Test
    void cancelReservation_AlreadyCancelled_ThrowsException() {
        // Given
        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        when(reservationRepository.findByIdAndUserId(anyLong(), anyString())).thenReturn(Optional.of(reservation));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
                () -> reservationService.cancelReservation(1L, "testuser"));

        assertEquals("Reservation is already cancelled", exception.getMessage());
        verify(reservationRepository).findByIdAndUserId(1L, "testuser");
        verify(reservationRepository, never()).save(any(Reservation.class));
    }
}
