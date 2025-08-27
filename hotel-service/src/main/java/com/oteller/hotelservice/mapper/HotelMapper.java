package com.oteller.hotelservice.mapper;

import com.oteller.hotelservice.dto.CreateHotelRequest;
import com.oteller.hotelservice.dto.HotelDto;
import com.oteller.hotelservice.entity.Hotel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {RoomMapper.class})
public interface HotelMapper {
    
    HotelDto toDto(Hotel hotel);
    
    List<HotelDto> toDtoList(List<Hotel> hotels);
    
    @Mapping(target = "rooms", ignore = true)
    Hotel toEntity(CreateHotelRequest request);

    @Mapping(target = "rooms", ignore = true)
    void updateEntity(CreateHotelRequest request, @MappingTarget Hotel hotel);
}
