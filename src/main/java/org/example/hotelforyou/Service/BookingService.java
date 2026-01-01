package org.example.hotelforyou.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hotelforyou.DTO.request.BookingRequestDTO;
import org.example.hotelforyou.DTO.response.BookingResponseDTO;
import org.example.hotelforyou.DTO.response.PageResponseDTO;
import org.example.hotelforyou.Entities.Booking;
import org.example.hotelforyou.Entities.Room;
import org.example.hotelforyou.Entities.User;
import org.example.hotelforyou.mapstruct.BookingMapper;
import org.example.hotelforyou.StatisticService.KafkaProducerService;
import org.example.hotelforyou.Exception.BadRequestException;
import org.example.hotelforyou.Exception.ConflictException;
import org.example.hotelforyou.Exception.NotFoundException;
import org.example.hotelforyou.Repository.BookingRepository;
import org.example.hotelforyou.Repository.RoomRepository;
import org.example.hotelforyou.Repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final KafkaProducerService kafkaProducerService;

    @Transactional(readOnly = true)
    public BookingResponseDTO getBookingById(Long id) {
        log.debug("Getting booking by ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found with id: " + id));

        return bookingMapper.toResponseDTO(booking);
    }

    @Transactional
    public BookingResponseDTO createBooking(BookingRequestDTO dto) {
        log.info("Creating booking for room ID: {} and user ID: {}", dto.getRoomId(), dto.getUserId());

        // Проверка дат
        if (dto.getCheckInDate().isAfter(dto.getCheckOutDate())) {
            throw new BadRequestException("Check-in date must be before check-out date");
        }

        if (dto.getCheckInDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Check-in date must be in the future");
        }

        // Проверка, что бронирование не больше 30 дней
        long daysBetween = ChronoUnit.DAYS.between(dto.getCheckInDate(), dto.getCheckOutDate());
        if (daysBetween > 30) {
            throw new BadRequestException("Booking cannot exceed 30 days");
        }

        // Находим комнату
        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found"));

        // Находим пользователя
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Проверяем доступность комнаты на выбранные даты
        boolean hasConflict = bookingRepository.existsConflictingBooking(
                dto.getRoomId(), dto.getCheckInDate(), dto.getCheckOutDate());

        if (hasConflict) {
            throw new ConflictException("Room is not available for the selected dates");
        }

        // Проверяем даты недоступности комнаты
        if (room.getUnavailableDates() != null) {
            boolean isUnavailable = room.getUnavailableDates().stream()
                    .anyMatch(unavailableDate ->
                            !unavailableDate.isBefore(dto.getCheckInDate()) &&
                                    !unavailableDate.isAfter(dto.getCheckOutDate()));

            if (isUnavailable) {
                throw new ConflictException("Room is unavailable for the selected dates");
            }
        }

        // Создаем бронирование
        Booking booking = bookingMapper.toEntity(dto);
        booking.setRoom(room);
        booking.setUser(user);

        booking = bookingRepository.save(booking);

        // Отправляем событие в Kafka
        try {
            kafkaProducerService.sendBookingEvent(user.getId(), booking);
            log.info("Booking event sent to Kafka for booking ID: {}", booking.getId());
        } catch (Exception e) {
            log.error("Failed to send booking event to Kafka: {}", e.getMessage());
            // Не прерываем выполнение, если Kafka недоступна
        }

        Booking savedBooking = bookingRepository.save(booking);
        return bookingMapper.toResponseDTO(savedBooking);
    }




    @Transactional
    public void cancelBooking(Long id) {
        log.info("Cancelling booking with ID: {}", id);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found with id: " + id));

        // Проверяем, что отмена возможна (не позже чем за 24 часа до заезда)
        if (booking.getCheckInDate().minusDays(1).isBefore(LocalDate.now())) {
            throw new BadRequestException("Booking can only be cancelled at least 24 hours before check-in");
        }

        bookingRepository.delete(booking);
        log.info("Booking cancelled: {}", id);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<BookingResponseDTO> getUserBookings(Long userId, Pageable pageable) {
        log.debug("Getting bookings for user ID: {}", userId);

        Page<Booking> bookingPage = bookingRepository.findByUserId(userId, pageable);

        return PageResponseDTO.of(
                bookingPage.getContent().stream()
                        .map(bookingMapper::toResponseDTO)
                        .toList(),
                bookingPage.getNumber(),
                bookingPage.getSize(),
                bookingPage.getTotalElements(),
                bookingPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<BookingResponseDTO> getAllBookings(Pageable pageable) {
        log.debug("Getting all bookings");

        Page<Booking> bookingPage = bookingRepository.findAll(pageable);

        return PageResponseDTO.of(
                bookingPage.getContent().stream()
                        .map(bookingMapper::toResponseDTO)
                        .toList(),
                bookingPage.getNumber(),
                bookingPage.getSize(),
                bookingPage.getTotalElements(),
                bookingPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public boolean isRoomAvailable(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        if (checkIn.isAfter(checkOut)) {
            return false;
        }

        return !bookingRepository.existsConflictingBooking(roomId, checkIn, checkOut);
    }
}