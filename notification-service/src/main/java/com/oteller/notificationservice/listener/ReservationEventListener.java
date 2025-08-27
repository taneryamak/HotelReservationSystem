package com.oteller.notificationservice.listener;

import com.oteller.common.event.ReservationEvent;
import com.oteller.notificationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationEventListener {
    
    private final EmailService emailService;
    
    @KafkaListener(topics = "reservation-events", groupId = "notification-service-group")
    public void handleReservationEvent(
            @Payload ReservationEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {
        
        log.info("Received reservation event from topic: {}, partition: {}, offset: {}", topic, partition, offset);
        log.info("Event details: {}", event);
        
        try {
            switch (event.getEventType()) {
                case "CREATED":
                    handleReservationCreated(event);
                    break;
                case "CANCELLED":
                    handleReservationCancelled(event);
                    break;
                case "UPDATED":
                    handleReservationUpdated(event);
                    break;
                default:
                    log.warn("Unknown event type: {}", event.getEventType());
            }
            
            // Acknowledge the message after successful processing
            acknowledgment.acknowledge();
            log.info("Successfully processed reservation event: {}", event.getReservationId());
            
        } catch (Exception e) {
            log.error("Error processing reservation event: {}", event.getReservationId(), e);
            // In a production environment, you might want to implement retry logic
            // or send the message to a dead letter queue
            acknowledgment.acknowledge(); // Acknowledge to prevent infinite retries
        }
    }
    
    private void handleReservationCreated(ReservationEvent event) {
        log.info("Processing reservation created event for reservation ID: {}", event.getReservationId());
        emailService.sendReservationConfirmationEmail(event);
        
        // Additional notification logic can be added here
        // For example: SMS notifications, push notifications, etc.
        log.info("Reservation confirmation notifications sent for reservation ID: {}", event.getReservationId());
    }
    
    private void handleReservationCancelled(ReservationEvent event) {
        log.info("Processing reservation cancelled event for reservation ID: {}", event.getReservationId());
        emailService.sendReservationCancellationEmail(event);
        
        // Additional cancellation logic can be added here
        log.info("Reservation cancellation notifications sent for reservation ID: {}", event.getReservationId());
    }
    
    private void handleReservationUpdated(ReservationEvent event) {
        log.info("Processing reservation updated event for reservation ID: {}", event.getReservationId());
        
        // Handle reservation updates
        // This could include sending update notifications to guests
        log.info("Reservation update notifications processed for reservation ID: {}", event.getReservationId());
    }
}
