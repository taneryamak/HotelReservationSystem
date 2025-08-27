package com.oteller.reservationservice.client;

import com.oteller.common.dto.ApiResponse;
import com.oteller.reservationservice.dto.RoomDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "hotel-service-rooms", url = "http://hotel-service:8082", path = "/rooms")
public interface RoomServiceClient {
    
    @GetMapping("/{id}")
    ApiResponse<RoomDto> getRoomById(@PathVariable Long id);
    
    @PatchMapping("/{id}/availability")
    ApiResponse<Void> updateRoomAvailability(@PathVariable Long id, @RequestParam boolean available);
}
