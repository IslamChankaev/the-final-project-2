package org.example.hotelforyou.DTO;


import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RoomFilterDTO {
    private Long id;
    private String name;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer minGuests;
    private Integer maxGuests;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Long hotelId;
}