package org.example.hotelforyou.StatisticService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hotelforyou.Entities.Booking;
import org.example.hotelforyou.Entities.User;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, StatisticEvent> kafkaTemplate;

    public void sendUserRegistrationEvent(User user) {
        StatisticEvent event = new StatisticEvent();
        event.setEventType(StatisticEvent.EventType.USER_REGISTRATION);
        event.setUserId(user.getId());
        event.setEventTime(LocalDateTime.now());

        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("email", user.getEmail());
        data.put("role", user.getRole().name());

        event.setEventData(data);

        try {
            kafkaTemplate.send("statistic-events", event);
            log.info("User registration event sent to Kafka for user ID: {}", user.getId());
        } catch (Exception e) {
            log.error("Failed to send user registration event to Kafka: {}", e.getMessage());
        }
    }

    public void sendBookingEvent(Long userId, Booking booking) {
        StatisticEvent event = new StatisticEvent();
        event.setEventType(StatisticEvent.EventType.ROOM_BOOKING);
        event.setUserId(userId);
        event.setEventTime(LocalDateTime.now());

        Map<String, Object> data = new HashMap<>();
        data.put("booking_id", booking.getId());
        data.put("room_id", booking.getRoom().getId());
        data.put("hotel_id", booking.getRoom().getHotel().getId());
        data.put("check_in_date", booking.getCheckInDate().toString());
        data.put("check_out_date", booking.getCheckOutDate().toString());
        data.put("duration_days",
                java.time.temporal.ChronoUnit.DAYS.between(
                        booking.getCheckInDate(), booking.getCheckOutDate()));

        event.setEventData(data);

        try {
            kafkaTemplate.send("statistic-events", event);
            log.info("Booking event sent to Kafka for booking ID: {}", booking.getId());
        } catch (Exception e) {
            log.error("Failed to send booking event to Kafka: {}", e.getMessage());
        }
    }

    public void sendRatingUpdateEvent(Long userId, Long hotelId, Double oldRating, Double newRating) {
        StatisticEvent event = new StatisticEvent();
        event.setEventType(StatisticEvent.EventType.RATING_UPDATE);
        event.setUserId(userId);
        event.setEventTime(LocalDateTime.now());

        Map<String, Object> data = new HashMap<>();
        data.put("hotel_id", hotelId);
        data.put("old_rating", oldRating);
        data.put("new_rating", newRating);
        data.put("rating_change", newRating - oldRating);

        event.setEventData(data);

        try {
            kafkaTemplate.send("statistic-events", event);
            log.info("Rating update event sent to Kafka for hotel ID: {}", hotelId);
        } catch (Exception e) {
            log.error("Failed to send rating update event to Kafka: {}", e.getMessage());
        }
    }
}