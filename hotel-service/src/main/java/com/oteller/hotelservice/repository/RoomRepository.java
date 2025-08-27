package com.oteller.hotelservice.repository;

import com.oteller.hotelservice.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    List<Room> findByHotelId(Long hotelId);
    
    List<Room> findByHotelIdAndAvailable(Long hotelId, boolean available);
    
    Optional<Room> findByHotelIdAndRoomNumber(Long hotelId, String roomNumber);
    
    List<Room> findByRoomType(Room.RoomType roomType);
    
    List<Room> findByCapacityGreaterThanEqual(int capacity);
    
    List<Room> findByPricePerNightBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    @Query("SELECT r FROM Room r WHERE r.hotel.id = :hotelId AND " +
           "(:roomType IS NULL OR r.roomType = :roomType) AND " +
           "(:minCapacity IS NULL OR r.capacity >= :minCapacity) AND " +
           "(:maxPrice IS NULL OR r.pricePerNight <= :maxPrice) AND " +
           "r.available = true")
    List<Room> findAvailableRoomsWithFilters(@Param("hotelId") Long hotelId,
                                           @Param("roomType") Room.RoomType roomType,
                                           @Param("minCapacity") Integer minCapacity,
                                           @Param("maxPrice") BigDecimal maxPrice);
}
