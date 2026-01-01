package org.example.hotelforyou.DTO;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class HotelRatingUpdateDTO {
    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating cannot exceed 5")
    private Integer newMark;
}