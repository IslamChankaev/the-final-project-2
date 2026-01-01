package org.example.hotelforyou.mapstruct;


import org.example.hotelforyou.DTO.request.HotelRequestDTO;
import org.example.hotelforyou.DTO.response.HotelResponseDTO;
import org.example.hotelforyou.DTO.response.HotelSimpleDTO;
import org.example.hotelforyou.Entities.Hotel;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        uses = {RoomMapper.class},
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface HotelMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "rating", constant = "0.0")
    @Mapping(target = "ratingCount", constant = "0")
    @Mapping(target = "rooms", ignore = true)
    Hotel toEntity(HotelRequestDTO dto);

    HotelResponseDTO toResponseDTO(Hotel hotel);

    HotelSimpleDTO toSimpleDTO(Hotel hotel);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(HotelRequestDTO dto, @MappingTarget Hotel hotel);
}