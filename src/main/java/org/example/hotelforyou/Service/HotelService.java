package org.example.hotelforyou.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hotelforyou.DTO.HotelFilterDTO;
import org.example.hotelforyou.DTO.request.HotelRequestDTO;
import org.example.hotelforyou.DTO.response.HotelResponseDTO;
import org.example.hotelforyou.DTO.response.PageResponseDTO;
import org.example.hotelforyou.Entities.Hotel;
import org.example.hotelforyou.mapstruct.HotelMapper;
import org.example.hotelforyou.Exception.BadRequestException;
import org.example.hotelforyou.Exception.ConflictException;
import org.example.hotelforyou.Exception.NotFoundException;
import org.example.hotelforyou.Repository.HotelRepository;
import org.example.hotelforyou.Specification.HotelSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Slf4j
public class HotelService {

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;

    @Transactional
    public HotelResponseDTO createHotel(HotelRequestDTO dto) {
        log.info("Creating hotel: {}", dto.getName());

        if (hotelRepository.existsByNameAndCity(dto.getName(), dto.getCity())) {
            throw new ConflictException("Hotel with this name already exists in the city");
        }

        Hotel hotel = hotelMapper.toEntity(dto);

        if (dto.getDistanceFromCityCenter() < 0) {
            throw new BadRequestException("Distance from city center cannot be negative");
        }

        hotel = hotelRepository.save(hotel);

        log.info("Hotel created with ID: {}", hotel.getId());
        return hotelMapper.toResponseDTO(hotel);
    }

    @Transactional(readOnly = true)
    public HotelResponseDTO getHotelById(Long id) {
        log.debug("Getting hotel by ID: {}", id);

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Hotel not found with id: " + id));

        return hotelMapper.toResponseDTO(hotel);
    }

    @Transactional
    public HotelResponseDTO updateHotel(Long id, HotelRequestDTO dto) {
        log.info("Updating hotel with ID: {}", id);

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Hotel not found with id: " + id));

        if (dto.getDistanceFromCityCenter() != null && dto.getDistanceFromCityCenter() < 0) {
            throw new BadRequestException("Distance from city center cannot be negative");
        }

        hotelMapper.updateEntityFromDTO(dto, hotel);
        hotel = hotelRepository.save(hotel);

        log.info("Hotel updated: {}", hotel.getName());
        return hotelMapper.toResponseDTO(hotel);
    }

    @Transactional
    public void deleteHotel(Long id) {
        log.info("Deleting hotel with ID: {}", id);

        if (!hotelRepository.existsById(id)) {
            throw new NotFoundException("Hotel not found with id: " + id);
        }

        hotelRepository.deleteById(id);
        log.info("Hotel deleted: {}", id);
    }

    @Transactional
    public HotelResponseDTO updateHotelRating(Long hotelId, Integer newMark) {
        log.info("Updating rating for hotel ID: {} with new mark: {}", hotelId, newMark);

        if (newMark < 1 || newMark > 5) {
            throw new BadRequestException("Rating must be between 1 and 5");
        }

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new NotFoundException("Hotel not found with id: " + hotelId));

        // Формула обновления рейтинга
        double currentRating = hotel.getRating();
        int ratingCount = hotel.getRatingCount();

        // Для первого рейтинга
        if (ratingCount == 0) {
            hotel.setRating(newMark.doubleValue());
            hotel.setRatingCount(1);
        } else {
            // totalRating = rating × numberOfRating
            double totalRating = currentRating * ratingCount;

            // totalRating = totalRating – rating + newMark
            totalRating = totalRating - currentRating + newMark;

            // rating = totalRating / numberOfRating (округление до одного знака)
            double newRating = totalRating / ratingCount;
            newRating = BigDecimal.valueOf(newRating)
                    .setScale(1, RoundingMode.HALF_UP)
                    .doubleValue();

            hotel.setRating(newRating);
            hotel.setRatingCount(ratingCount + 1);
        }

        hotel = hotelRepository.save(hotel);

        log.info("Hotel rating updated: {} -> {}", currentRating, hotel.getRating());
        return hotelMapper.toResponseDTO(hotel);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<HotelResponseDTO> getAllHotels(Pageable pageable) {
        log.debug("Getting all hotels with pagination: {}", pageable);

        Page<Hotel> hotelPage = hotelRepository.findAll(pageable);

        return PageResponseDTO.of(
                hotelPage.getContent().stream()
                        .map(hotelMapper::toResponseDTO)
                        .toList(),
                hotelPage.getNumber(),
                hotelPage.getSize(),
                hotelPage.getTotalElements(),
                hotelPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<HotelResponseDTO> getHotelsWithFilters(
            HotelFilterDTO filter,
            Pageable pageable) {

        log.debug("Filtering hotels with DTO: {}", filter);

        Specification<Hotel> spec = HotelSpecification.withFilters(filter);
        Page<Hotel> hotelPage = hotelRepository.findAll(spec, pageable);

        return PageResponseDTO.of(
                hotelPage.getContent().stream()
                        .map(hotelMapper::toResponseDTO)
                        .toList(),
                hotelPage.getNumber(),
                hotelPage.getSize(),
                hotelPage.getTotalElements(),
                hotelPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<HotelResponseDTO> getHotelsWithFilters(
            Long id, String name, String advertisementTitle,
            String city, String address, Double minDistance,
            Double maxDistance, Double minRating, Double maxRating,
            Integer minRatingCount, Integer maxRatingCount,
            int page, int size, String sortBy, String sortDirection) {

        log.debug("Filtering hotels with parameters: id={}, name={}, city={}", id, name, city);

        // Создаем DTO фильтра
        HotelFilterDTO filter = new HotelFilterDTO();
        filter.setId(id);
        filter.setName(name);
        filter.setAdvertisementTitle(advertisementTitle);
        filter.setCity(city);
        filter.setAddress(address);
        filter.setMinDistance(minDistance);
        filter.setMaxDistance(maxDistance);
        filter.setMinRating(minRating);
        filter.setMaxRating(maxRating);
        filter.setMinRatingCount(minRatingCount);
        filter.setMaxRatingCount(maxRatingCount);

        // Создаем Pageable с сортировкой
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return getHotelsWithFilters(filter, pageable);
    }
}