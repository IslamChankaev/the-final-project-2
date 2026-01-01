package org.example.hotelforyou.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.hotelforyou.StatisticService.StatisticService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@Tag(name = "Statistics", description = "API для работы со статистикой")
public class StatisticController {

    private final StatisticService statisticService;

    @Operation(
            summary = "Экспорт статистики в CSV",
            description = "Экспортирует все статистические данные в CSV файл (только для администраторов)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "CSV файл сгенерирован"),
            @ApiResponse(responseCode = "403", description = "Нет прав доступа")
    })
    @GetMapping("/export/csv")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InputStreamResource> exportStatisticsToCsv() {
        InputStreamResource resource = statisticService.exportStatisticsToCsv();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=statistics_" +
                        java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm")) + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource);
    }

    @Operation(summary = "Получить количество статистических событий")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Количество событий получено"),
            @ApiResponse(responseCode = "403", description = "Нет прав доступа")
    })
    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> getStatisticsCount() {
        long count = statisticService.getTotalEvents();
        return ResponseEntity.ok(count);
    }

    @Operation(summary = "Получить количество событий по типу")
    @GetMapping("/count/{eventType}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> getStatisticsCountByType(
            @Parameter(description = "Тип события")
            @PathVariable String eventType) {

        org.example.hotelforyou.StatisticService.StatisticEvent.EventType type;
        try {
            type = org.example.hotelforyou.StatisticService.StatisticEvent.EventType.valueOf(eventType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid event type: " + eventType);
        }

        long count = statisticService.getEventsByType(type);
        return ResponseEntity.ok(count);
    }
}