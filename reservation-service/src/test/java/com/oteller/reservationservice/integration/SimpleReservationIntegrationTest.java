package com.oteller.reservationservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oteller.reservationservice.dto.CreateReservationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestPropertySource(properties = {
    "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false",
    "spring.cloud.config.enabled=false"
})
class SimpleReservationIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("reservation_test_db")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createReservation_InvalidData_ReturnsBadRequest() {
        // Given - Invalid request with missing fields
        CreateReservationRequest request = new CreateReservationRequest();
        request.setHotelId(null); // Invalid null hotel ID
        request.setRoomId(null); // Invalid null room ID
        request.setGuestName(""); // Invalid empty name
        request.setGuestEmail("invalid-email"); // Invalid email format
        request.setCheckInDate(LocalDate.now().minusDays(1)); // Past date
        request.setCheckOutDate(LocalDate.now().minusDays(2)); // Before check-in

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/reservations",
                request,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getReservations_Success() {
        // Given
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.set("X-User-Id", "test-user-123");
        org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/reservations",
                org.springframework.http.HttpMethod.GET,
                entity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("content");
    }

    @Test
    void getReservation_NotFound_Returns404() {
        // Given
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.set("X-User-Id", "test-user-123");
        org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

        // When
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    "http://localhost:" + port + "/reservations/999",
                    org.springframework.http.HttpMethod.GET,
                    entity,
                    String.class
            );

            // Then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            // RestTemplate throws exception for 4xx/5xx, which is expected
            assertThat(e.getMessage()).contains("404");
        }
    }

    @Test
    void cancelReservation_NotFound_Returns404() {
        // Given
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.set("X-User-Id", "test-user-123");
        org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

        // When
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    "http://localhost:" + port + "/reservations/999/cancel",
                    org.springframework.http.HttpMethod.PATCH,
                    entity,
                    String.class
            );

            // Then - Should return 404 for non-existent reservation
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            // RestTemplate throws exception for 4xx/5xx, which is expected
            assertThat(e.getMessage()).contains("404");
        }
    }
}
