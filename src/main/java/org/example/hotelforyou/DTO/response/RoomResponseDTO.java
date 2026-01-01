package org.example.hotelforyou.DTO.response;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class RoomResponseDTO {
    private Long id;
    private String name;
    private String description;
    private Integer number;
    private BigDecimal price;
    private Integer maxGuests;
    private List<String> unavailableDates;
    private HotelSimpleDTO hotel;
}

