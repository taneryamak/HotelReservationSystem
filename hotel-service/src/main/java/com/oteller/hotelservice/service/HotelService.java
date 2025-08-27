package com.oteller.hotelservice.service;

import com.oteller.common.exception.ResourceNotFoundException;
import com.oteller.hotelservice.dto.CreateHotelRequest;
import com.oteller.hotelservice.dto.HotelDto;
import com.oteller.hotelservice.entity.Hotel;
import com.oteller.hotelservice.mapper.HotelMapper;
import com.oteller.hotelservice.repository.HotelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HotelService {
    
    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;
    
    @Transactional
    public HotelDto createHotel(CreateHotelRequest request) {
        log.info("Creating new hotel: {}", request.getName());
        
        Hotel hotel = hotelMapper.toEntity(request);
        hotel = hotelRepository.save(hotel);
        
        log.info("Hotel created successfully with ID: {}", hotel.getId());
        return hotelMapper.toDto(hotel);
    }
    
    @Cacheable(value = "hotels", key = "#id")
    public HotelDto getHotelById(Long id) {
        log.info("Fetching hotel with ID: {}", id);
        
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
                
        return hotelMapper.toDto(hotel);
    }
    
    public Page<HotelDto> getAllHotels(String name, String address, Integer starRating, Pageable pageable) {
        log.info("Fetching hotels with filters - name: {}, address: {}, starRating: {}", name, address, starRating);
        
        Page<Hotel> hotels = hotelRepository.findHotelsWithFilters(name, address, starRating, pageable);
        return hotels.map(hotelMapper::toDto);
    }
    
    public List<HotelDto> searchHotelsByName(String name) {
        log.info("Searching hotels by name: {}", name);
        
        List<Hotel> hotels = hotelRepository.findByNameContainingIgnoreCase(name);
        return hotelMapper.toDtoList(hotels);
    }
    
    @Transactional
    @CacheEvict(value = "hotels", key = "#id")
    public HotelDto updateHotel(Long id, CreateHotelRequest request) {
        log.info("Updating hotel with ID: {}", id);
        
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
                
        hotelMapper.updateEntity(request, hotel);
        hotel = hotelRepository.save(hotel);
        
        log.info("Hotel updated successfully: {}", hotel.getId());
        return hotelMapper.toDto(hotel);
    }
    
    @Transactional
    @CacheEvict(value = "hotels", key = "#id")
    public void deleteHotel(Long id) {
        log.info("Deleting hotel with ID: {}", id);
        
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
                
        hotelRepository.delete(hotel);
        log.info("Hotel deleted successfully: {}", id);
    }
}
