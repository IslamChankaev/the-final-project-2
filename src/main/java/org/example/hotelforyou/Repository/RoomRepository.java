package org.example.hotelforyou.Repository;

import org.example.hotelforyou.Entities.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long>,
        JpaSpecificationExecutor<Room> {

    List<Room> findByHotelId(Long hotelId);

    Page<Room> findByHotelId(Long hotelId, Pageable pageable);

    @Query("SELECT r FROM Room r WHERE r.hotel.id = :hotelId AND r.maxGuests >= :guests")
    List<Room> findAvailableByHotelAndGuests(@Param("hotelId") Long hotelId,
                                             @Param("guests") Integer guests);

    @Query("SELECT r FROM Room r WHERE r.id NOT IN " +
            "(SELECT b.room.id FROM Booking b WHERE " +
            "(:checkIn BETWEEN b.checkInDate AND b.checkOutDate) OR " +
            "(:checkOut BETWEEN b.checkInDate AND b.checkOutDate) OR " +
            "(b.checkInDate BETWEEN :checkIn AND :checkOut))")
    List<Room> findAvailableRooms(@Param("checkIn") LocalDate checkIn,
                                  @Param("checkOut") LocalDate checkOut);
}