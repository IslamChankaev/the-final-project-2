package org.example.hotelforyou.DTO.response;

import lombok.Data;
import lombok.Setter;
import java.time.LocalDate;

@Data
public class BookingResponseDTO {
    private Long id;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private RoomSimpleDTO room;
    private UserSimpleDTO user;

    @Data
    public static class RoomSimpleDTO {
        private Long id;
        private String name;
        private Integer number;
        private Long hotelId;
        private String hotelName;
    }

    @Data
    public static class UserSimpleDTO {
        private Long id;
        private String username;
        private String email;
    }
}