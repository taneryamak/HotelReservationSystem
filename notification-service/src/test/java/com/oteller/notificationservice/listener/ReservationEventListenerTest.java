package com.oteller.notificationservice.listener;

import com.oteller.common.event.ReservationEvent;
import com.oteller.notificationservice.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationEventListenerTest {

    @Mock
    private EmailService emailService;

    @Mock
    private Acknowledgment acknowledgment;

    @InjectMocks
    private ReservationEventListener reservationEventListener;

    private ReservationEvent reservationCreatedEvent;
    private ReservationEvent reservationCancelledEvent;

    @BeforeEach
    void setUp() {
        reservationCreatedEvent = ReservationEvent.builder()
                .reservationId(1L)
                .hotelId(1L)
                .roomId(1L)
                .guestName("John Doe")
                .checkInDate(LocalDate.now().plusDays(1))
                .checkOutDate(LocalDate.now().plusDays(3))
                .eventTime(LocalDateTime.now())
                .eventType("CREATED")
                .build();

        reservationCancelledEvent = ReservationEvent.builder()
                .reservationId(1L)
                .hotelId(1L)
                .roomId(1L)
                .guestName("John Doe")
                .checkInDate(LocalDate.now().plusDays(1))
                .checkOutDate(LocalDate.now().plusDays(3))
                .eventTime(LocalDateTime.now())
                .eventType("CANCELLED")
                .build();
    }

    @Test
    void handleReservationEvent_CreatedEvent_Success() {
        // When
        reservationEventListener.handleReservationEvent(
                reservationCreatedEvent, "reservation-events", 0, 0L, acknowledgment);

        // Then
        verify(emailService).sendReservationConfirmationEmail(reservationCreatedEvent);
        verify(acknowledgment).acknowledge();
    }

    @Test
    void handleReservationEvent_CancelledEvent_Success() {
        // When
        reservationEventListener.handleReservationEvent(
                reservationCancelledEvent, "reservation-events", 0, 0L, acknowledgment);

        // Then
        verify(emailService).sendReservationCancellationEmail(reservationCancelledEvent);
        verify(acknowledgment).acknowledge();
    }

    @Test
    void handleReservationEvent_UnknownEventType_AcknowledgesMessage() {
        // Given
        ReservationEvent unknownEvent = ReservationEvent.builder()
                .reservationId(1L)
                .hotelId(1L)
                .roomId(1L)
                .guestName("John Doe")
                .checkInDate(LocalDate.now().plusDays(1))
                .checkOutDate(LocalDate.now().plusDays(3))
                .eventTime(LocalDateTime.now())
                .eventType("UNKNOWN")
                .build();

        // When
        reservationEventListener.handleReservationEvent(
                unknownEvent, "reservation-events", 0, 0L, acknowledgment);

        // Then
        verify(emailService, never()).sendReservationConfirmationEmail(any());
        verify(emailService, never()).sendReservationCancellationEmail(any());
        verify(acknowledgment).acknowledge();
    }

    @Test
    void handleReservationEvent_ExceptionThrown_AcknowledgesMessage() {
        // Given
        doThrow(new RuntimeException("Email service error"))
                .when(emailService).sendReservationConfirmationEmail(any());

        // When
        reservationEventListener.handleReservationEvent(
                reservationCreatedEvent, "reservation-events", 0, 0L, acknowledgment);

        // Then
        verify(emailService).sendReservationConfirmationEmail(reservationCreatedEvent);
        verify(acknowledgment).acknowledge(); // Should still acknowledge to prevent infinite retries
    }
}
