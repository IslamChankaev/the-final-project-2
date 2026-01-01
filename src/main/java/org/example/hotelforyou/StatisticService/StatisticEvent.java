package org.example.hotelforyou.StatisticService;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "statistic_events")
@Data
public class StatisticEvent {
    @Id
    private String id;

    @Indexed
    @Field("event_type")
    private EventType eventType;

    @Indexed
    @Field("user_id")
    private Long userId;

    @Indexed
    @Field("event_time")
    private LocalDateTime eventTime;

    @Field("event_data")
    private Map<String, Object> eventData;

    public enum EventType {
        USER_REGISTRATION,
        ROOM_BOOKING,
        RATING_UPDATE,
        HOTEL_VIEW
    }
}