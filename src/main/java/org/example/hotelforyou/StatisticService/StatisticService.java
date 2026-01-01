package org.example.hotelforyou.StatisticService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hotelforyou.Repository.StatisticRepository;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatisticService {

    private final StatisticRepository statisticRepository;

    public InputStreamResource exportStatisticsToCsv() {
        log.info("Exporting statistics to CSV");

        List<StatisticEvent> events = statisticRepository.findAll();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(outputStream);

        // Заголовок CSV
        writer.println("Event ID,Event Type,User ID,Event Time,Event Data");

        // Данные
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (StatisticEvent event : events) {
            String eventData = event.getEventData() != null ?
                    event.getEventData().toString().replace(",", ";") : "";

            writer.println(String.format("%s,%s,%d,%s,%s",
                    event.getId(),
                    event.getEventType().name(),
                    event.getUserId(),
                    event.getEventTime().format(formatter),
                    eventData
            ));
        }

        writer.flush();

        byte[] csvBytes = outputStream.toByteArray();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(csvBytes);

        log.info("Exported {} events to CSV", events.size());
        return new InputStreamResource(inputStream);
    }

    public long getTotalEvents() {
        return statisticRepository.count();
    }

    public long getEventsByType(StatisticEvent.EventType eventType) {
        return statisticRepository.findByEventType(eventType).size();
    }

    public List<StatisticEvent> getEventsInPeriod(LocalDateTime start, LocalDateTime end) {
        return statisticRepository.findByEventTimeBetween(start, end);
    }
}
