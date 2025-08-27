package com.oteller.reservationservice.client;

import com.oteller.common.dto.ApiResponse;
import com.oteller.reservationservice.dto.HotelDto;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "hotel-service", path = "/hotels")
public interface HotelServiceClient {
    
    @GetMapping("/{id}")
    ApiResponse<HotelDto> getHotelById(@PathVariable Long id);
}
