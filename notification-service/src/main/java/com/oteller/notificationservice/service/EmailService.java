package com.oteller.notificationservice.service;

import com.oteller.common.event.ReservationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    public void sendReservationConfirmationEmail(ReservationEvent event) {
        log.info("=== EMAIL SIMULATION ===");
        log.info("Sending reservation confirmation email for reservation ID: {}", event.getReservationId());
        log.info("To: Guest - {}", event.getGuestName());
        log.info("Subject: Reservation Confirmation - Hotel Booking #{}", event.getReservationId());
        log.info("Content:");
        log.info("Dear {},", event.getGuestName());
        log.info("Your reservation has been confirmed!");
        log.info("Reservation Details:");
        log.info("- Reservation ID: {}", event.getReservationId());
        log.info("- Hotel ID: {}", event.getHotelId());
        log.info("- Room ID: {}", event.getRoomId());
        log.info("- Check-in Date: {}", event.getCheckInDate());
        log.info("- Check-out Date: {}", event.getCheckOutDate());
        log.info("Thank you for choosing our hotel!");
        log.info("========================");
        
        // Simulate email sending delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public void sendReservationCancellationEmail(ReservationEvent event) {
        log.info("=== EMAIL SIMULATION ===");
        log.info("Sending reservation cancellation email for reservation ID: {}", event.getReservationId());
        log.info("To: Guest - {}", event.getGuestName());
        log.info("Subject: Reservation Cancelled - Hotel Booking #{}", event.getReservationId());
        log.info("Content:");
        log.info("Dear {},", event.getGuestName());
        log.info("Your reservation has been cancelled.");
        log.info("Cancelled Reservation Details:");
        log.info("- Reservation ID: {}", event.getReservationId());
        log.info("- Hotel ID: {}", event.getHotelId());
        log.info("- Room ID: {}", event.getRoomId());
        log.info("- Check-in Date: {}", event.getCheckInDate());
        log.info("- Check-out Date: {}", event.getCheckOutDate());
        log.info("If you have any questions, please contact our support team.");
        log.info("========================");
        
        // Simulate email sending delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
