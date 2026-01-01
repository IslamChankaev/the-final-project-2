package org.example.hotelforyou.Service;

import lombok.RequiredArgsConstructor;
import org.example.hotelforyou.Repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingSecurityService {

    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public boolean isBookingOwner(Long bookingId, Long userId) {
        return bookingRepository.findById(bookingId)
                .map(booking -> booking.getUser().getId().equals(userId))
                .orElse(false);
    }
}