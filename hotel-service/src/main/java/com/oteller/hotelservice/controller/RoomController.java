package com.oteller.hotelservice.controller;

import com.oteller.common.dto.ApiResponse;
import com.oteller.hotelservice.dto.CreateRoomRequest;
import com.oteller.hotelservice.dto.RoomDto;
import com.oteller.hotelservice.entity.Room;
import com.oteller.hotelservice.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class RoomController {
    
    private final RoomService roomService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<RoomDto>> createRoom(@Valid @RequestBody CreateRoomRequest request) {
        RoomDto room = roomService.createRoom(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Room created successfully", room));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RoomDto>> getRoomById(@PathVariable Long id) {
        RoomDto room = roomService.getRoomById(id);
        return ResponseEntity.ok(ApiResponse.success(room));
    }
    
    @GetMapping("/hotel/{hotelId}")
    public ResponseEntity<ApiResponse<List<RoomDto>>> getRoomsByHotelId(@PathVariable Long hotelId) {
        List<RoomDto> rooms = roomService.getRoomsByHotelId(hotelId);
        return ResponseEntity.ok(ApiResponse.success(rooms));
    }
    
    @GetMapping("/hotel/{hotelId}/available")
    public ResponseEntity<ApiResponse<List<RoomDto>>> getAvailableRoomsByHotelId(@PathVariable Long hotelId) {
        List<RoomDto> rooms = roomService.getAvailableRoomsByHotelId(hotelId);
        return ResponseEntity.ok(ApiResponse.success(rooms));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<RoomDto>>> searchAvailableRooms(
            @RequestParam Long hotelId,
            @RequestParam(required = false) Room.RoomType roomType,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(required = false) BigDecimal maxPrice) {
        List<RoomDto> rooms = roomService.searchAvailableRooms(hotelId, roomType, minCapacity, maxPrice);
        return ResponseEntity.ok(ApiResponse.success(rooms));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RoomDto>> updateRoom(
            @PathVariable Long id,
            @Valid @RequestBody CreateRoomRequest request) {
        RoomDto room = roomService.updateRoom(id, request);
        return ResponseEntity.ok(ApiResponse.success("Room updated successfully", room));
    }
    
    @PatchMapping("/{id}/availability")
    public ResponseEntity<ApiResponse<Void>> updateRoomAvailability(
            @PathVariable Long id,
            @RequestParam boolean available) {
        roomService.updateRoomAvailability(id, available);
        return ResponseEntity.ok(ApiResponse.success("Room availability updated successfully", null));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok(ApiResponse.success("Room deleted successfully", null));
    }
}
