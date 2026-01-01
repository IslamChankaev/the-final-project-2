package org.example.hotelforyou.Repository;

import org.example.hotelforyou.StatisticService.StatisticEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StatisticRepository extends MongoRepository<StatisticEvent, String> {

    List<StatisticEvent> findByEventType(StatisticEvent.EventType eventType);

    List<StatisticEvent> findByUserId(Long userId);

    @Query("{ 'event_time': { $gte: ?0, $lte: ?1 } }")
    List<StatisticEvent> findByEventTimeBetween(LocalDateTime start, LocalDateTime end);

    @Query("{ 'event_type': ?0, 'event_time': { $gte: ?1, $lte: ?2 } }")
    List<StatisticEvent> findByEventTypeAndEventTimeBetween(
            StatisticEvent.EventType eventType,
            LocalDateTime start,
            LocalDateTime end);

    @Query("{ 'event_type': ?0 }")
    Page<StatisticEvent> findByEventTypePaged(StatisticEvent.EventType eventType, Pageable pageable);

    long countByEventType(StatisticEvent.EventType eventType);

    long countByUserId(Long userId);
}
