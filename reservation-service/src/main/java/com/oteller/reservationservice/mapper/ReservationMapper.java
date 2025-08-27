package com.oteller.reservationservice.mapper;

import com.oteller.reservationservice.dto.CreateReservationRequest;
import com.oteller.reservationservice.dto.ReservationDto;
import com.oteller.reservationservice.entity.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ReservationMapper {
    
    ReservationDto toDto(Reservation reservation);
    
    List<ReservationDto> toDtoList(List<Reservation> reservations);
    
    @Mapping(target = "status", constant = "PENDING")
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "userId", ignore = true)
    Reservation toEntity(CreateReservationRequest request);

    @Mapping(target = "status", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "userId", ignore = true)
    void updateEntity(CreateReservationRequest request, @MappingTarget Reservation reservation);
}
