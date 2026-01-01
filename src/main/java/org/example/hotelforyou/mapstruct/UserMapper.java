package org.example.hotelforyou.mapstruct;

import org.example.hotelforyou.DTO.request.UserRequestDTO;
import org.example.hotelforyou.DTO.response.UserResponseDTO;
import org.example.hotelforyou.Entities.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    User toEntity(UserRequestDTO dto);

    UserResponseDTO toResponseDTO(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDTO(UserRequestDTO dto, @MappingTarget User user);
}