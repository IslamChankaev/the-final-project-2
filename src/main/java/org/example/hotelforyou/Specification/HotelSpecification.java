package org.example.hotelforyou.Specification;


import jakarta.persistence.criteria.Predicate;
import org.example.hotelforyou.DTO.HotelFilterDTO;
import org.example.hotelforyou.Entities.Hotel;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import java.util.ArrayList;
import java.util.List;

public class HotelSpecification {

    public static Specification<Hotel> withFilters(HotelFilterDTO filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter == null) {
                return criteriaBuilder.conjunction();
            }

            if (filter.getId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("id"), filter.getId()));
            }

            if (StringUtils.hasText(filter.getName())) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + filter.getName().toLowerCase() + "%"
                ));
            }

            if (StringUtils.hasText(filter.getAdvertisementTitle())) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("advertisementTitle")),
                        "%" + filter.getAdvertisementTitle().toLowerCase() + "%"
                ));
            }

            if (StringUtils.hasText(filter.getCity())) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("city")),
                        "%" + filter.getCity().toLowerCase() + "%"
                ));
            }

            if (StringUtils.hasText(filter.getAddress())) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("address")),
                        "%" + filter.getAddress().toLowerCase() + "%"
                ));
            }

            if (filter.getMinDistance() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("distanceFromCityCenter"), filter.getMinDistance()
                ));
            }

            if (filter.getMaxDistance() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("distanceFromCityCenter"), filter.getMaxDistance()
                ));
            }

            if (filter.getMinRating() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("rating"), filter.getMinRating()
                ));
            }

            if (filter.getMaxRating() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("rating"), filter.getMaxRating()
                ));
            }

            if (filter.getMinRatingCount() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("ratingCount"), filter.getMinRatingCount()
                ));
            }

            if (filter.getMaxRatingCount() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("ratingCount"), filter.getMaxRatingCount()
                ));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}