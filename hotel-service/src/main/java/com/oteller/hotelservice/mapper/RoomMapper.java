package com.oteller.hotelservice.mapper;

import com.oteller.hotelservice.dto.CreateRoomRequest;
import com.oteller.hotelservice.dto.RoomDto;
import com.oteller.hotelservice.entity.Room;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring", 
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface RoomMapper {
    
    @Mapping(source = "hotel.id", target = "hotelId")
    RoomDto toDto(Room room);
    
    List<RoomDto> toDtoList(List<Room> rooms);
    
    @Mapping(target = "hotel", ignore = true)
    @Mapping(target = "available", constant = "true")
    Room toEntity(CreateRoomRequest request);

    @Mapping(target = "hotel", ignore = true)
    void updateEntity(CreateRoomRequest request, @MappingTarget Room room);
}
