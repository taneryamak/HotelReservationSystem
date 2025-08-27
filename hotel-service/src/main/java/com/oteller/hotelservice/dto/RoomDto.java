package com.oteller.hotelservice.dto;

import com.oteller.hotelservice.entity.Room;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDto {
    
    private Long id;
    private Long hotelId;
    private String roomNumber;
    private Room.RoomType roomType;
    private int capacity;
    private BigDecimal pricePerNight;
    private String description;
    private boolean available;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
