package com.oteller.hotelservice.repository;

import com.oteller.hotelservice.entity.Hotel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {
    
    List<Hotel> findByNameContainingIgnoreCase(String name);
    
    List<Hotel> findByAddressContainingIgnoreCase(String address);
    
    List<Hotel> findByStarRating(int starRating);
    
    @Query(value = "SELECT * FROM hotels h WHERE " +
           "(:name IS NULL OR h.name ILIKE CONCAT('%', :name, '%')) AND " +
           "(:address IS NULL OR h.address ILIKE CONCAT('%', :address, '%')) AND " +
           "(:starRating IS NULL OR h.star_rating = :starRating)", nativeQuery = true)
    Page<Hotel> findHotelsWithFilters(@Param("name") String name,
                                     @Param("address") String address,
                                     @Param("starRating") Integer starRating,
                                     Pageable pageable);
}
