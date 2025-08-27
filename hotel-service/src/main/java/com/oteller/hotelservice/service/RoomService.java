package com.oteller.hotelservice.service;

import com.oteller.common.exception.BusinessException;
import com.oteller.common.exception.ResourceNotFoundException;
import com.oteller.hotelservice.dto.CreateRoomRequest;
import com.oteller.hotelservice.dto.RoomDto;
import com.oteller.hotelservice.entity.Hotel;
import com.oteller.hotelservice.entity.Room;
import com.oteller.hotelservice.mapper.RoomMapper;
import com.oteller.hotelservice.repository.HotelRepository;
import com.oteller.hotelservice.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomService {
    
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final RoomMapper roomMapper;
    
    @Transactional
    @CacheEvict(value = "hotels", key = "#request.hotelId")
    public RoomDto createRoom(CreateRoomRequest request) {
        log.info("Creating new room for hotel ID: {}", request.getHotelId());
        
        Hotel hotel = hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", request.getHotelId()));
        
        // Check if room number already exists in the hotel
        if (roomRepository.findByHotelIdAndRoomNumber(request.getHotelId(), request.getRoomNumber()).isPresent()) {
            throw new BusinessException("Room number already exists in this hotel", HttpStatus.CONFLICT);
        }
        
        Room room = roomMapper.toEntity(request);
        room.setHotel(hotel);
        room = roomRepository.save(room);
        
        log.info("Room created successfully with ID: {}", room.getId());
        return roomMapper.toDto(room);
    }
    
    @Cacheable(value = "rooms", key = "#id")
    public RoomDto getRoomById(Long id) {
        log.info("Fetching room with ID: {}", id);
        
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
                
        return roomMapper.toDto(room);
    }
    
    public List<RoomDto> getRoomsByHotelId(Long hotelId) {
        log.info("Fetching rooms for hotel ID: {}", hotelId);
        
        List<Room> rooms = roomRepository.findByHotelId(hotelId);
        return roomMapper.toDtoList(rooms);
    }
    
    public List<RoomDto> getAvailableRoomsByHotelId(Long hotelId) {
        log.info("Fetching available rooms for hotel ID: {}", hotelId);
        
        List<Room> rooms = roomRepository.findByHotelIdAndAvailable(hotelId, true);
        return roomMapper.toDtoList(rooms);
    }
    
    public List<RoomDto> searchAvailableRooms(Long hotelId, Room.RoomType roomType, 
                                            Integer minCapacity, BigDecimal maxPrice) {
        log.info("Searching available rooms with filters - hotelId: {}, roomType: {}, minCapacity: {}, maxPrice: {}", 
                hotelId, roomType, minCapacity, maxPrice);
        
        List<Room> rooms = roomRepository.findAvailableRoomsWithFilters(hotelId, roomType, minCapacity, maxPrice);
        return roomMapper.toDtoList(rooms);
    }
    
    @Transactional
    @CacheEvict(value = {"rooms", "hotels"}, key = "#id")
    public RoomDto updateRoom(Long id, CreateRoomRequest request) {
        log.info("Updating room with ID: {}", id);
        
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
        
        // Check if room number already exists in the hotel (excluding current room)
        roomRepository.findByHotelIdAndRoomNumber(room.getHotel().getId(), request.getRoomNumber())
                .ifPresent(existingRoom -> {
                    if (!existingRoom.getId().equals(id)) {
                        throw new BusinessException("Room number already exists in this hotel", HttpStatus.CONFLICT);
                    }
                });
        
        roomMapper.updateEntity(request, room);
        room = roomRepository.save(room);
        
        log.info("Room updated successfully: {}", room.getId());
        return roomMapper.toDto(room);
    }
    
    @Transactional
    @CacheEvict(value = {"rooms", "hotels"}, allEntries = true)
    public void deleteRoom(Long id) {
        log.info("Deleting room with ID: {}", id);
        
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
                
        roomRepository.delete(room);
        log.info("Room deleted successfully: {}", id);
    }
    
    @Transactional
    @CacheEvict(value = "rooms", key = "#roomId")
    public void updateRoomAvailability(Long roomId, boolean available) {
        log.info("Updating room availability - ID: {}, available: {}", roomId, available);
        
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", roomId));
        
        room.setAvailable(available);
        roomRepository.save(room);
        
        log.info("Room availability updated successfully: {}", roomId);
    }
}
