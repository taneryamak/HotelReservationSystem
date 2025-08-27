package com.oteller.hotelservice.controller;

import com.oteller.common.dto.ApiResponse;
import com.oteller.hotelservice.dto.CreateHotelRequest;
import com.oteller.hotelservice.dto.HotelDto;
import com.oteller.hotelservice.service.HotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelController {
    
    private final HotelService hotelService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<HotelDto>> createHotel(@Valid @RequestBody CreateHotelRequest request) {
        HotelDto hotel = hotelService.createHotel(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Hotel created successfully", hotel));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<HotelDto>> getHotelById(@PathVariable Long id) {
        HotelDto hotel = hotelService.getHotelById(id);
        return ResponseEntity.ok(ApiResponse.success(hotel));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<Page<HotelDto>>> getAllHotels(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) Integer starRating,
            Pageable pageable) {
        Page<HotelDto> hotels = hotelService.getAllHotels(name, address, starRating, pageable);
        return ResponseEntity.ok(ApiResponse.success(hotels));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<HotelDto>>> searchHotelsByName(@RequestParam String name) {
        List<HotelDto> hotels = hotelService.searchHotelsByName(name);
        return ResponseEntity.ok(ApiResponse.success(hotels));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<HotelDto>> updateHotel(
            @PathVariable Long id,
            @Valid @RequestBody CreateHotelRequest request) {
        HotelDto hotel = hotelService.updateHotel(id, request);
        return ResponseEntity.ok(ApiResponse.success("Hotel updated successfully", hotel));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHotel(@PathVariable Long id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.ok(ApiResponse.success("Hotel deleted successfully", null));
    }
    
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Hotel service is running"));
    }
}
