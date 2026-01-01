package org.example.hotelforyou.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hotelforyou.DTO.RoomFilterDTO;
import org.example.hotelforyou.DTO.request.RoomRequestDTO;
import org.example.hotelforyou.DTO.response.PageResponseDTO;
import org.example.hotelforyou.DTO.response.RoomResponseDTO;
import org.example.hotelforyou.Entities.Hotel;
import org.example.hotelforyou.Entities.Room;
import org.example.hotelforyou.Exception.NotFoundException;
import org.example.hotelforyou.mapstruct.RoomMapper;
import org.example.hotelforyou.Repository.HotelRepository;
import org.example.hotelforyou.Repository.RoomRepository;
import org.example.hotelforyou.Specification.RoomSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final RoomMapper roomMapper;

    @Transactional
    public RoomResponseDTO createRoom(RoomRequestDTO dto) {
        log.info("Creating room: {}", dto.getName());

        Hotel hotel = hotelRepository.findById(dto.getHotelId())
                .orElseThrow(() -> new NotFoundException("Hotel not found with id: " + dto.getHotelId()));

        Room room = roomMapper.toEntity(dto);
        room.setHotel(hotel);
        room = roomRepository.save(room);

        log.info("Room created with ID: {}", room.getId());
        return roomMapper.toResponseDTO(room);
    }

    @Transactional(readOnly = true)
    public RoomResponseDTO getRoomById(Long id) {
        log.debug("Getting room by ID: {}", id);

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found with id: " + id));

        return roomMapper.toResponseDTO(room);
    }

    @Transactional
    public RoomResponseDTO updateRoom(Long id, RoomRequestDTO dto) {
        log.info("Updating room with ID: {}", id);

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found with id: " + id));

        if (dto.getHotelId() != null && !dto.getHotelId().equals(room.getHotel().getId())) {
            Hotel hotel = hotelRepository.findById(dto.getHotelId())
                    .orElseThrow(() -> new NotFoundException("Hotel not found with id: " + dto.getHotelId()));
            room.setHotel(hotel);
        }

        roomMapper.updateEntityFromDTO(dto, room);
        room = roomRepository.save(room);

        log.info("Room updated: {}", room.getName());
        return roomMapper.toResponseDTO(room);
    }

    @Transactional
    public void deleteRoom(Long id) {
        log.info("Deleting room with ID: {}", id);

        if (!roomRepository.existsById(id)) {
            throw new NotFoundException("Room not found with id: " + id);
        }

        roomRepository.deleteById(id);
        log.info("Room deleted: {}", id);
    }

    @Transactional(readOnly = true)
    public PageResponseDTO<RoomResponseDTO> getRoomsWithFilters(
            RoomFilterDTO filter, Pageable pageable) {
        log.debug("Filtering rooms with: {}", filter);

        Specification<Room> spec = RoomSpecification.withFilters(filter);
        Page<Room> roomPage = roomRepository.findAll(spec, pageable);

        return PageResponseDTO.of(
                roomPage.getContent().stream()
                        .map(roomMapper::toResponseDTO)
                        .toList(),
                roomPage.getNumber(),
                roomPage.getSize(),
                roomPage.getTotalElements(),
                roomPage.getTotalPages()
        );
    }
}