package org.example.hotelforyou.StatisticService;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hotelforyou.Repository.StatisticRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final StatisticRepository statisticRepository;

    @KafkaListener(topics = "statistic-events", groupId = "hotel-booking-group")
    public void consumeStatisticEvent(StatisticEvent event) {
        log.info("Received statistic event: {} for user ID: {}",
                event.getEventType(), event.getUserId());

        try {
            statisticRepository.save(event);
            log.info("Statistic event saved to MongoDB: {}", event.getId());
        } catch (Exception e) {
            log.error("Failed to save statistic event to MongoDB: {}", e.getMessage());
        }
    }
}