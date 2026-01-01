package org.example.hotelforyou.DTO.response;

import lombok.Data;
import org.example.hotelforyou.Entities.User;
import org.example.hotelforyou.Entities.UserRole;

@Data
public class UserResponseDTO {
    private Long id;
    private String username;
    private String email;
    private UserRole role;
}