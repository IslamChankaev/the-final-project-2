package org.example.hotelforyou.DTO.response;

import lombok.Data;

@Data
public class HotelResponseDTO {
    private Long id;
    private String name;
    private String advertisementTitle;
    private String city;
    private String address;
    private Double distanceFromCityCenter;
    private Double rating;
    private Integer ratingCount;
}