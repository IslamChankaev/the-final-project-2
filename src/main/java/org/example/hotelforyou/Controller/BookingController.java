package org.example.hotelforyou.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.hotelforyou.DTO.request.BookingRequestDTO;
import org.example.hotelforyou.DTO.response.BookingResponseDTO;
import org.example.hotelforyou.DTO.response.PageResponseDTO;
import org.example.hotelforyou.Service.BookingService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Validated
@Tag(name = "Bookings", description = "API для работы с бронированиями")
public class BookingController {

    private final BookingService bookingService;

    @Operation(
            summary = "Создать новое бронирование",
            description = "Создает новое бронирование комнаты на указанные даты"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Бронирование создано"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные"),
            @ApiResponse(responseCode = "404", description = "Комната или пользователь не найдены"),
            @ApiResponse(responseCode = "409", description = "Комната недоступна на выбранные даты")
    })
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<BookingResponseDTO> createBooking(
            @Valid @RequestBody BookingRequestDTO dto) {
        BookingResponseDTO booking = bookingService.createBooking(dto);
        return new ResponseEntity<>(booking, HttpStatus.CREATED);
    }

    @Operation(summary = "Получить бронирование по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Бронирование найдено"),
            @ApiResponse(responseCode = "404", description = "Бронирование не найдено")
    })
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<BookingResponseDTO> getBookingById(
            @Parameter(description = "ID бронирования") @PathVariable Long id) {
        BookingResponseDTO booking = bookingService.getBookingById(id);
        return ResponseEntity.ok(booking);
    }

    @Operation(summary = "Отменить бронирование")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Бронирование отменено"),
            @ApiResponse(responseCode = "404", description = "Бронирование не найдено"),
            @ApiResponse(responseCode = "400", description = "Слишком поздно для отмены")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @bookingSecurityService.isBookingOwner(#id, authentication.principal.id)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Получить все бронирования пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список бронирований получен")
    })
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.id")
    public ResponseEntity<PageResponseDTO<BookingResponseDTO>> getUserBookings(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        PageResponseDTO<BookingResponseDTO> bookings = bookingService.getUserBookings(userId, pageable);
        return ResponseEntity.ok(bookings);
    }

    @Operation(summary = "Получить все бронирования (только для администраторов)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список всех бронирований"),
            @ApiResponse(responseCode = "403", description = "Нет прав доступа")
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponseDTO<BookingResponseDTO>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        PageResponseDTO<BookingResponseDTO> bookings = bookingService.getAllBookings(pageable);
        return ResponseEntity.ok(bookings);
    }

    @Operation(summary = "Проверить доступность комнаты на даты")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результат проверки доступности")
    })
    @GetMapping("/availability")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Boolean> checkRoomAvailability(
            @RequestParam Long roomId,
            @RequestParam String checkIn,
            @RequestParam String checkOut) {

        java.time.LocalDate checkInDate = java.time.LocalDate.parse(checkIn);
        java.time.LocalDate checkOutDate = java.time.LocalDate.parse(checkOut);

        boolean isAvailable = bookingService.isRoomAvailable(roomId, checkInDate, checkOutDate);
        return ResponseEntity.ok(isAvailable);
    }
}