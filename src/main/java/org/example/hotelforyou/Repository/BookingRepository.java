package org.example.hotelforyou.Repository;

import org.example.hotelforyou.Entities.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

    Page<Booking> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.room.id = :roomId AND " +
            "((:checkIn BETWEEN b.checkInDate AND b.checkOutDate) OR " +
            "(:checkOut BETWEEN b.checkInDate AND b.checkOutDate) OR " +
            "(b.checkInDate BETWEEN :checkIn AND :checkOut))")
    boolean existsConflictingBooking(@Param("roomId") Long roomId,
                                     @Param("checkIn") LocalDate checkIn,
                                     @Param("checkOut") LocalDate checkOut);

    @Query("SELECT b FROM Booking b WHERE " +
            "b.checkInDate >= :startDate AND b.checkOutDate <= :endDate")
    List<Booking> findBookingsInPeriod(@Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);
}