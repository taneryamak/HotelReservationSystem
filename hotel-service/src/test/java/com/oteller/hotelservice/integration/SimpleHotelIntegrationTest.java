package com.oteller.hotelservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oteller.hotelservice.dto.CreateHotelRequest;
import com.oteller.hotelservice.dto.CreateRoomRequest;
import com.oteller.hotelservice.entity.Room;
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

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestPropertySource(properties = {
    "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false",
    "spring.cloud.config.enabled=false"
})
class SimpleHotelIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("hotel_test_db")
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
    void createHotel_Success() {
        // Given
        CreateHotelRequest request = new CreateHotelRequest();
        request.setName("Test Hotel");
        request.setDescription("A test hotel");
        request.setAddress("123 Test Street, Test City, Test Country");
        request.setStarRating(4);
        request.setPhoneNumber("+90 555 123 4567");
        request.setEmail("test@testhotel.com");

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/hotels",
                request,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).contains("Test Hotel");
    }

    @Test
    void getHotels_Success() {
        // Given - First create a hotel
        CreateHotelRequest hotelRequest = new CreateHotelRequest();
        hotelRequest.setName("List Test Hotel");
        hotelRequest.setDescription("A hotel for list test");
        hotelRequest.setAddress("456 List Street, List City, List Country");
        hotelRequest.setStarRating(3);
        hotelRequest.setPhoneNumber("+90 555 987 6543");
        hotelRequest.setEmail("list@testhotel.com");

        restTemplate.postForEntity(
                "http://localhost:" + port + "/hotels",
                hotelRequest,
                String.class
        );

        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/hotels",
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("List Test Hotel");
    }

    @Test
    void createRoom_Success() {
        // Given - First create a hotel
        CreateHotelRequest hotelRequest = new CreateHotelRequest();
        hotelRequest.setName("Room Test Hotel");
        hotelRequest.setDescription("A hotel for room test");
        hotelRequest.setAddress("789 Room Street, Room City, Room Country");
        hotelRequest.setStarRating(5);
        hotelRequest.setPhoneNumber("+90 555 111 2222");
        hotelRequest.setEmail("room@testhotel.com");

        ResponseEntity<String> hotelResponse = restTemplate.postForEntity(
                "http://localhost:" + port + "/hotels",
                hotelRequest,
                String.class
        );

        // Extract hotel ID from response (assuming it's in the response)
        Long hotelId = 1L; // Simplified for test

        // When - Create a room
        CreateRoomRequest roomRequest = new CreateRoomRequest();
        roomRequest.setHotelId(hotelId);
        roomRequest.setRoomNumber("101");
        roomRequest.setRoomType(Room.RoomType.DELUXE);
        roomRequest.setPricePerNight(new BigDecimal("200.00"));
        roomRequest.setCapacity(2);
        roomRequest.setDescription("Deluxe room with city view");

        ResponseEntity<String> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/rooms",
                roomRequest,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).contains("101");
    }

    @Test
    void createHotel_InvalidData_ReturnsBadRequest() {
        // Given - Invalid request with missing fields
        CreateHotelRequest request = new CreateHotelRequest();
        request.setName(""); // Invalid empty name
        request.setStarRating(6); // Invalid rating (should be 1-5)

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/hotels",
                request,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
