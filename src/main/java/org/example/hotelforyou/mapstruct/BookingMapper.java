package org.example.hotelforyou.mapstruct;

import org.example.hotelforyou.DTO.request.BookingRequestDTO;
import org.example.hotelforyou.DTO.response.BookingResponseDTO;
import org.example.hotelforyou.Entities.Booking;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        uses = {RoomMapper.class, UserMapper.class},
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface BookingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "room", ignore = true)
    @Mapping(target = "user", ignore = true)
    Booking toEntity(BookingRequestDTO dto);

    BookingResponseDTO toResponseDTO(Booking booking);
}