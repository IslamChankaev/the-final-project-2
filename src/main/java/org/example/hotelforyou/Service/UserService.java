package org.example.hotelforyou.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hotelforyou.DTO.request.UserRequestDTO;
import org.example.hotelforyou.DTO.response.UserResponseDTO;
import org.example.hotelforyou.Entities.User;
import org.example.hotelforyou.mapstruct.UserMapper;
import org.example.hotelforyou.Exception.ConflictException;
import org.example.hotelforyou.Exception.NotFoundException;
import org.example.hotelforyou.Repository.UserRepository;
import org.example.hotelforyou.StatisticService.KafkaProducerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final KafkaProducerService kafkaProducerService;

    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        log.debug("Getting user by ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));

        return userMapper.toResponseDTO(user);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getUserByUsername(String username) {
        log.debug("Getting user by username: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found with username: " + username));

        return userMapper.toResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO createUser(UserRequestDTO dto) {
        log.info("Creating user: {}", dto.getUsername());

        // Проверка уникальности username и email
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ConflictException("Username already exists: " + dto.getUsername());
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already exists: " + dto.getEmail());
        }

        User user = userMapper.toEntity(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        user = userRepository.save(user);

        // Отправляем событие в Kafka
        try {
            kafkaProducerService.sendUserRegistrationEvent(user);
            log.info("User registration event sent to Kafka for user ID: {}", user.getId());
        } catch (Exception e) {
            log.error("Failed to send user registration event to Kafka: {}", e.getMessage());
            // Не прерываем выполнение, если Kafka недоступна
        }

        log.info("User created with ID: {}", user.getId());
        return userMapper.toResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO updateUser(Long id, UserRequestDTO dto) {
        log.info("Updating user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));

        // Проверка уникальности username, если изменился
        if (!user.getUsername().equals(dto.getUsername()) &&
                userRepository.existsByUsername(dto.getUsername())) {
            throw new ConflictException("Username already exists: " + dto.getUsername());
        }

        // Проверка уникальности email, если изменился
        if (!user.getEmail().equals(dto.getEmail()) &&
                userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already exists: " + dto.getEmail());
        }

        userMapper.updateEntityFromDTO(dto, user);

        // Шифруем пароль, если он был изменен
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        user = userRepository.save(user);

        log.info("User updated: {}", user.getUsername());
        return userMapper.toResponseDTO(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);

        if (!userRepository.existsById(id)) {
            throw new NotFoundException("User not found with id: " + id);
        }

        userRepository.deleteById(id);
        log.info("User deleted: {}", id);
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> getAllUsers(Pageable pageable) {
        log.debug("Getting all users with pagination: {}", pageable);

        Page<User> userPage = userRepository.findAll(pageable);

        return userPage.map(userMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}