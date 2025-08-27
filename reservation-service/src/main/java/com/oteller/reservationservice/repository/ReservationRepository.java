package com.oteller.reservationservice.repository;

import com.oteller.reservationservice.entity.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    List<Reservation> findByUserId(String userId);
    
    Page<Reservation> findByUserId(String userId, Pageable pageable);
    
    List<Reservation> findByHotelId(Long hotelId);
    
    List<Reservation> findByRoomId(Long roomId);
    
    List<Reservation> findByStatus(Reservation.ReservationStatus status);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reservation r WHERE r.roomId = :roomId AND r.status != 'CANCELLED' AND " +
           "((r.checkInDate <= :checkOutDate AND r.checkOutDate >= :checkInDate))")
    List<Reservation> findConflictingReservations(@Param("roomId") Long roomId,
                                                 @Param("checkInDate") LocalDate checkInDate,
                                                 @Param("checkOutDate") LocalDate checkOutDate);
    
    @Query("SELECT r FROM Reservation r WHERE r.userId = :userId AND " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:hotelId IS NULL OR r.hotelId = :hotelId)")
    Page<Reservation> findUserReservationsWithFilters(@Param("userId") String userId,
                                                     @Param("status") Reservation.ReservationStatus status,
                                                     @Param("hotelId") Long hotelId,
                                                     Pageable pageable);
    
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.roomId = :roomId AND r.status != 'CANCELLED' AND " +
           "r.checkInDate <= :date AND r.checkOutDate >= :date")
    long countActiveReservationsForRoomOnDate(@Param("roomId") Long roomId, @Param("date") LocalDate date);
    
    Optional<Reservation> findByIdAndUserId(Long id, String userId);
}
