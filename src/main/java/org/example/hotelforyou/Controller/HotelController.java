package org.example.hotelforyou.Controller;

import org.example.hotelforyou.DTO.HotelFilterDTO;
import org.example.hotelforyou.DTO.request.*;
import org.example.hotelforyou.DTO.response.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hotelforyou.Service.HotelService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
@Validated
@Tag(name = "Hotels", description = "API для работы с отелями")
public class HotelController {

    private final HotelService hotelService;

    @Operation(summary = "Получить отель по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Отель найден"),
            @ApiResponse(responseCode = "404", description = "Отель не найден")
    })
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<HotelResponseDTO> getHotelById(
            @Parameter(description = "ID отеля") @PathVariable Long id) {
        HotelResponseDTO hotel = hotelService.getHotelById(id);
        return ResponseEntity.ok(hotel);
    }

    @Operation(summary = "Создать новый отель")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Отель создан"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные"),
            @ApiResponse(responseCode = "409", description = "Отель уже существует"),
            @ApiResponse(responseCode = "403", description = "Нет прав доступа")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<HotelResponseDTO> createHotel(
            @Valid @RequestBody HotelRequestDTO dto) {
        HotelResponseDTO createdHotel = hotelService.createHotel(dto);
        return new ResponseEntity<>(createdHotel, HttpStatus.CREATED);
    }

    @Operation(summary = "Обновить информацию об отеле")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Отель обновлен"),
            @ApiResponse(responseCode = "404", description = "Отель не найден"),
            @ApiResponse(responseCode = "403", description = "Нет прав доступа")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HotelResponseDTO> updateHotel(
            @PathVariable Long id,
            @Valid @RequestBody HotelRequestDTO dto) {
        HotelResponseDTO updatedHotel = hotelService.updateHotel(id, dto);
        return ResponseEntity.ok(updatedHotel);
    }

    @Operation(summary = "Удалить отель")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Отель удален"),
            @ApiResponse(responseCode = "404", description = "Отель не найден"),
            @ApiResponse(responseCode = "403", description = "Нет прав доступа")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Обновить рейтинг отеля")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Рейтинг обновлен"),
            @ApiResponse(responseCode = "404", description = "Отель не найден"),
            @ApiResponse(responseCode = "400", description = "Некорректный рейтинг")
    })
    @PutMapping("/{id}/rating")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<HotelResponseDTO> updateHotelRating(
            @PathVariable Long id,
            @RequestParam @Parameter(description = "Новая оценка (1-5)") Integer newMark) {
        HotelResponseDTO updatedHotel = hotelService.updateHotelRating(id, newMark);
        return ResponseEntity.ok(updatedHotel);
    }

    @Operation(summary = "Получить список отелей с фильтрацией")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список отелей получен")
    })
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PageResponseDTO<HotelResponseDTO>> getAllHotels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponseDTO<HotelResponseDTO> hotels = hotelService.getAllHotels(pageable);
        return ResponseEntity.ok(hotels);
    }

    @Operation(summary = "Поиск отелей с фильтрацией")
    @PostMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PageResponseDTO<HotelResponseDTO>> searchHotels(
            @Valid @RequestBody HotelFilterDTO filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponseDTO<HotelResponseDTO> result = hotelService.getHotelsWithFilters(filter, pageable);
        return ResponseEntity.ok(result);
    }
}