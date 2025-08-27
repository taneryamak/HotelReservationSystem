package com.oteller.hotelservice.service;

import com.oteller.common.exception.ResourceNotFoundException;
import com.oteller.hotelservice.dto.CreateHotelRequest;
import com.oteller.hotelservice.dto.HotelDto;
import com.oteller.hotelservice.entity.Hotel;
import com.oteller.hotelservice.mapper.HotelMapper;
import com.oteller.hotelservice.repository.HotelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private HotelMapper hotelMapper;

    @InjectMocks
    private HotelService hotelService;

    private CreateHotelRequest createHotelRequest;
    private Hotel hotel;
    private HotelDto hotelDto;

    @BeforeEach
    void setUp() {
        createHotelRequest = new CreateHotelRequest();
        createHotelRequest.setName("Grand Hotel");
        createHotelRequest.setAddress("Istanbul, Turkey");
        createHotelRequest.setStarRating(5);
        createHotelRequest.setDescription("Luxury hotel");
        createHotelRequest.setPhoneNumber("+90 212 123 4567");
        createHotelRequest.setEmail("info@grandhotel.com");

        hotel = Hotel.builder()
                .name("Grand Hotel")
                .address("Istanbul, Turkey")
                .starRating(5)
                .description("Luxury hotel")
                .phoneNumber("+90 212 123 4567")
                .email("info@grandhotel.com")
                .build();
        hotel.setId(1L); // Set id manually since it comes from BaseEntity

        hotelDto = HotelDto.builder()
                .id(1L)
                .name("Grand Hotel")
                .address("Istanbul, Turkey")
                .starRating(5)
                .description("Luxury hotel")
                .phoneNumber("+90 212 123 4567")
                .email("info@grandhotel.com")
                .build();
    }

    @Test
    void createHotel_Success() {
        // Given
        when(hotelMapper.toEntity(any(CreateHotelRequest.class))).thenReturn(hotel);
        when(hotelRepository.save(any(Hotel.class))).thenReturn(hotel);
        when(hotelMapper.toDto(any(Hotel.class))).thenReturn(hotelDto);

        // When
        HotelDto result = hotelService.createHotel(createHotelRequest);

        // Then
        assertNotNull(result);
        assertEquals("Grand Hotel", result.getName());
        assertEquals("Istanbul, Turkey", result.getAddress());
        assertEquals(5, result.getStarRating());

        verify(hotelMapper).toEntity(createHotelRequest);
        verify(hotelRepository).save(hotel);
        verify(hotelMapper).toDto(hotel);
    }

    @Test
    void getHotelById_Success() {
        // Given
        when(hotelRepository.findById(anyLong())).thenReturn(Optional.of(hotel));
        when(hotelMapper.toDto(any(Hotel.class))).thenReturn(hotelDto);

        // When
        HotelDto result = hotelService.getHotelById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Grand Hotel", result.getName());

        verify(hotelRepository).findById(1L);
        verify(hotelMapper).toDto(hotel);
    }

    @Test
    void getHotelById_NotFound_ThrowsException() {
        // Given
        when(hotelRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> hotelService.getHotelById(1L));

        assertEquals("Hotel not found with id: '1'", exception.getMessage());
        verify(hotelRepository).findById(1L);
        verify(hotelMapper, never()).toDto(any(Hotel.class));
    }

    @Test
    void getAllHotels_Success() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Hotel> hotelPage = new PageImpl<>(List.of(hotel));
        when(hotelRepository.findHotelsWithFilters(any(), any(), any(), any(Pageable.class)))
                .thenReturn(hotelPage);
        when(hotelMapper.toDto(any(Hotel.class))).thenReturn(hotelDto);

        // When
        Page<HotelDto> result = hotelService.getAllHotels(null, null, null, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Grand Hotel", result.getContent().get(0).getName());

        verify(hotelRepository).findHotelsWithFilters(null, null, null, pageable);
    }

    @Test
    void updateHotel_Success() {
        // Given
        when(hotelRepository.findById(anyLong())).thenReturn(Optional.of(hotel));
        when(hotelRepository.save(any(Hotel.class))).thenReturn(hotel);
        when(hotelMapper.toDto(any(Hotel.class))).thenReturn(hotelDto);

        // When
        HotelDto result = hotelService.updateHotel(1L, createHotelRequest);

        // Then
        assertNotNull(result);
        assertEquals("Grand Hotel", result.getName());

        verify(hotelRepository).findById(1L);
        verify(hotelMapper).updateEntity(createHotelRequest, hotel);
        verify(hotelRepository).save(hotel);
        verify(hotelMapper).toDto(hotel);
    }

    @Test
    void deleteHotel_Success() {
        // Given
        when(hotelRepository.findById(anyLong())).thenReturn(Optional.of(hotel));

        // When
        hotelService.deleteHotel(1L);

        // Then
        verify(hotelRepository).findById(1L);
        verify(hotelRepository).delete(hotel);
    }

    @Test
    void deleteHotel_NotFound_ThrowsException() {
        // Given
        when(hotelRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> hotelService.deleteHotel(1L));

        assertEquals("Hotel not found with id: '1'", exception.getMessage());
        verify(hotelRepository).findById(1L);
        verify(hotelRepository, never()).delete(any(Hotel.class));
    }
}
