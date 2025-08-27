package com.oteller.hotelservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oteller.hotelservice.dto.CreateHotelRequest;
import com.oteller.hotelservice.entity.Hotel;
import com.oteller.hotelservice.repository.HotelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@Testcontainers
@Transactional
class HotelControllerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("hotel_test_db")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private HotelRepository hotelRepository;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.redis.host", () -> "localhost");
        registry.add("spring.redis.port", () -> "6379");
    }

    @BeforeEach
    void setUp() {
        hotelRepository.deleteAll();
    }

    @Test
    void createHotel_Success() throws Exception {
        CreateHotelRequest request = new CreateHotelRequest();
        request.setName("Grand Hotel");
        request.setAddress("Istanbul, Turkey");
        request.setStarRating(5);
        request.setDescription("Luxury hotel");
        request.setPhoneNumber("+90 212 123 4567");
        request.setEmail("info@grandhotel.com");

        mockMvc.perform(post("/hotels")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Grand Hotel"))
                .andExpect(jsonPath("$.data.address").value("Istanbul, Turkey"))
                .andExpect(jsonPath("$.data.starRating").value(5));
    }

    @Test
    void createHotel_InvalidData_ReturnsBadRequest() throws Exception {
        CreateHotelRequest request = new CreateHotelRequest();
        request.setName(""); // Invalid name
        request.setStarRating(6); // Invalid star rating

        mockMvc.perform(post("/hotels")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors").exists());
    }

    @Test
    void getHotelById_Success() throws Exception {
        Hotel hotel = Hotel.builder()
                .name("Grand Hotel")
                .address("Istanbul, Turkey")
                .starRating(5)
                .description("Luxury hotel")
                .phoneNumber("+90 212 123 4567")
                .email("info@grandhotel.com")
                .build();
        hotel = hotelRepository.save(hotel);

        mockMvc.perform(get("/hotels/{id}", hotel.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Grand Hotel"))
                .andExpect(jsonPath("$.data.starRating").value(5));
    }

    @Test
    void getHotelById_NotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/hotels/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllHotels_Success() throws Exception {
        Hotel hotel1 = Hotel.builder()
                .name("Grand Hotel")
                .address("Istanbul, Turkey")
                .starRating(5)
                .build();
        Hotel hotel2 = Hotel.builder()
                .name("City Hotel")
                .address("Ankara, Turkey")
                .starRating(4)
                .build();
        
        hotelRepository.save(hotel1);
        hotelRepository.save(hotel2);

        mockMvc.perform(get("/hotels")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.totalElements").value(2));
    }

    @Test
    void updateHotel_Success() throws Exception {
        Hotel hotel = Hotel.builder()
                .name("Grand Hotel")
                .address("Istanbul, Turkey")
                .starRating(5)
                .build();
        hotel = hotelRepository.save(hotel);

        CreateHotelRequest updateRequest = new CreateHotelRequest();
        updateRequest.setName("Updated Grand Hotel");
        updateRequest.setAddress("Istanbul, Turkey");
        updateRequest.setStarRating(5);
        updateRequest.setDescription("Updated luxury hotel");

        mockMvc.perform(put("/hotels/{id}", hotel.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Updated Grand Hotel"))
                .andExpect(jsonPath("$.data.description").value("Updated luxury hotel"));
    }

    @Test
    void deleteHotel_Success() throws Exception {
        Hotel hotel = Hotel.builder()
                .name("Grand Hotel")
                .address("Istanbul, Turkey")
                .starRating(5)
                .build();
        hotel = hotelRepository.save(hotel);

        mockMvc.perform(delete("/hotels/{id}", hotel.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
