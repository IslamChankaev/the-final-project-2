package org.example.hotelforyou.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hotelforyou.DTO.RoomFilterDTO;
import org.example.hotelforyou.DTO.request.RoomRequestDTO;
import org.example.hotelforyou.DTO.response.PageResponseDTO;
import org.example.hotelforyou.DTO.response.RoomResponseDTO;
import org.example.hotelforyou.Service.RoomService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@Validated
@Tag(name = "Rooms", description = "API для работы с комнатами")
public class RoomController {

    private final RoomService roomService;

    @Operation(summary = "Получить комнату по ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RoomResponseDTO> getRoomById(@PathVariable Long id) {
        RoomResponseDTO room = roomService.getRoomById(id);
        return ResponseEntity.ok(room);
    }

    @Operation(summary = "Создать новую комнату")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<RoomResponseDTO> createRoom(@Valid @RequestBody RoomRequestDTO dto) {
        RoomResponseDTO createdRoom = roomService.createRoom(dto);
        return new ResponseEntity<>(createdRoom, HttpStatus.CREATED);
    }

    @Operation(summary = "Обновить информацию о комнате")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomResponseDTO> updateRoom(
            @PathVariable Long id,
            @Valid @RequestBody RoomRequestDTO dto) {
        RoomResponseDTO updatedRoom = roomService.updateRoom(id, dto);
        return ResponseEntity.ok(updatedRoom);
    }

    @Operation(summary = "Удалить комнату")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Поиск комнат с фильтрацией")
    @PostMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PageResponseDTO<RoomResponseDTO>> searchRooms(
            @Valid @RequestBody RoomFilterDTO filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponseDTO<RoomResponseDTO> result = roomService.getRoomsWithFilters(filter, pageable);
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Получить комнаты по отелю")
    @GetMapping("/hotel/{hotelId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PageResponseDTO<RoomResponseDTO>> getRoomsByHotel(
            @PathVariable Long hotelId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        RoomFilterDTO filter = new RoomFilterDTO();
        filter.setHotelId(hotelId);

        Pageable pageable = PageRequest.of(page, size);
        PageResponseDTO<RoomResponseDTO> result = roomService.getRoomsWithFilters(filter, pageable);
        return ResponseEntity.ok(result);
    }
}