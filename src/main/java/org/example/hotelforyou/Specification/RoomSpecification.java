package org.example.hotelforyou.Specification;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.example.hotelforyou.DTO.RoomFilterDTO;
import org.example.hotelforyou.Entities.Booking;
import org.example.hotelforyou.Entities.Room;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import java.util.ArrayList;
import java.util.List;

public class RoomSpecification {

    public static Specification<Room> withFilters(RoomFilterDTO filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("id"), filter.getId()));
            }

            if (StringUtils.hasText(filter.getName())) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + filter.getName().toLowerCase() + "%"
                ));
            }

            if (filter.getMinPrice() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("price"), filter.getMinPrice()
                ));
            }

            if (filter.getMaxPrice() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("price"), filter.getMaxPrice()
                ));
            }

            if (filter.getMinGuests() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("maxGuests"), filter.getMinGuests()
                ));
            }

            if (filter.getMaxGuests() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("maxGuests"), filter.getMaxGuests()
                ));
            }

            if (filter.getHotelId() != null) {
                predicates.add(criteriaBuilder.equal(
                        root.get("hotel").get("id"), filter.getHotelId()
                ));
            }

            // Фильтрация по датам (только если указаны обе даты)
            if (filter.getCheckInDate() != null && filter.getCheckOutDate() != null) {
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<Booking> bookingRoot = subquery.from(Booking.class);
                subquery.select(bookingRoot.get("room").get("id"));

                Predicate dateConflict = criteriaBuilder.or(
                        criteriaBuilder.between(
                                criteriaBuilder.literal(filter.getCheckInDate()),
                                bookingRoot.get("checkInDate"),
                                bookingRoot.get("checkOutDate")
                        ),
                        criteriaBuilder.between(
                                criteriaBuilder.literal(filter.getCheckOutDate()),
                                bookingRoot.get("checkInDate"),
                                bookingRoot.get("checkOutDate")
                        ),
                        criteriaBuilder.and(
                                criteriaBuilder.lessThanOrEqualTo(
                                        bookingRoot.get("checkInDate"), filter.getCheckOutDate()
                                ),
                                criteriaBuilder.greaterThanOrEqualTo(
                                        bookingRoot.get("checkOutDate"), filter.getCheckInDate()
                                )
                        )
                );

                subquery.where(
                        criteriaBuilder.and(
                                criteriaBuilder.equal(bookingRoot.get("room").get("id"), root.get("id")),
                                dateConflict
                        )
                );

                predicates.add(criteriaBuilder.not(criteriaBuilder.exists(subquery)));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}