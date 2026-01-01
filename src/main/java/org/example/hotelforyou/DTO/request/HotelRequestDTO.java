package org.example.hotelforyou.DTO.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Data
public class HotelRequestDTO {

    @NotBlank(message = "Hotel name cannot be blank")
    private String name;

    private String advertisementTitle;

    @NotBlank(message = "City cannot be blank")
    private String city;

    @NotBlank(message = "Address cannot be blank")
    private String address;

    @NotNull(message = "Distance from city center is required")
    @PositiveOrZero(message = "Distance cannot be negative")
    private Double distanceFromCityCenter;
}