package org.example.hotelforyou.mapstruct;

import org.example.hotelforyou.DTO.request.RoomRequestDTO;
import org.example.hotelforyou.DTO.response.RoomResponseDTO;
import org.example.hotelforyou.Entities.Room;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        uses = {HotelMapper.class},
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface RoomMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hotel", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    Room toEntity(RoomRequestDTO dto);

    @Mapping(target = "hotel", source = "hotel")
    RoomResponseDTO toResponseDTO(Room room);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(RoomRequestDTO dto, @MappingTarget Room room);
}