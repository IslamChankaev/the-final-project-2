package org.example.hotelforyou.Entities;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "hotels")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "advertisement_title", length = 200)
    private String advertisementTitle;

    @Column(name = "city", nullable = false, length = 50)
    private String city;

    @Column(name = "address", length = 200)
    private String address;

    @Column(name = "distance_from_city_center")
    private Double distanceFromCityCenter;

    @Column(name = "rating", columnDefinition = "DECIMAL(3,1) DEFAULT 0.0")
    private Double rating;

    @Column(name = "rating_count")
    private Integer ratingCount;

    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Room> rooms = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (rating == null) {
            rating = 0.0;
        }
        if (ratingCount == null) {
            ratingCount = 0;
        }
    }
}