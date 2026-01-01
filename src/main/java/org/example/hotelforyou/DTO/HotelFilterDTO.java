package org.example.hotelforyou.DTO;

import lombok.Data;
import org.example.hotelforyou.Entities.Hotel;
import org.springframework.data.jpa.domain.Specification;

@Data
public class HotelFilterDTO {
    private Long id;
    private String name;
    private String advertisementTitle;
    private String city;
    private String address;
    private Double minDistance;
    private Double maxDistance;
    private Double minRating;
    private Double maxRating;
    private Integer minRatingCount;
    private Integer maxRatingCount;
}