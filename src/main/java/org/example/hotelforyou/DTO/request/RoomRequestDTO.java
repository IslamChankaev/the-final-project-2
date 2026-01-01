package org.example.hotelforyou.DTO.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class RoomRequestDTO {

    @NotBlank(message = "Room name cannot be blank")
    private String name;

    private String description;

    @NotNull(message = "Room number is required")
    @Positive(message = "Room number must be positive")
    private Integer number;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    @NotNull(message = "Maximum guests is required")
    @Min(value = 1, message = "At least 1 guest is required")
    @Max(value = 10, message = "Maximum 10 guests allowed")
    private Integer maxGuests;

    @NotNull(message = "Hotel ID is required")
    private Long hotelId;
}