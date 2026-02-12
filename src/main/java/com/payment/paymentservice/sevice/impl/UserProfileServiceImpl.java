package com.payment.paymentservice.sevice.impl;
import com.payment.paymentservice.dto.UserDto;
import com.payment.paymentservice.exception.DuplicateResourceException;
import com.payment.paymentservice.exception.ResourceNotFoundException;
import com.payment.paymentservice.exception.ValidationException;
import com.payment.paymentservice.model.postgres.UserProfile;
import com.payment.paymentservice.repo.postgres.UserProfileRepo;
import com.payment.paymentservice.sevice.UserProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepo userProfileRepository;

    @Override
    @Transactional
    public UserProfile createUserProfile(UserDto userDto) {
        try {
            // Валидация входных данных
            validateUserDto(userDto);

            // Проверка на дубликаты
            if (userProfileRepository.existsByKeycloakId(userDto.getKeycloakId())) {
                throw new DuplicateResourceException("UserProfile", "keycloakId", userDto.getKeycloakId());
            }

            if (userProfileRepository.existsByEmail(userDto.getEmail())) {
                throw new DuplicateResourceException("UserProfile", "email", userDto.getEmail());
            }

            // Создание профиля
            UserProfile userProfile = new UserProfile(
                    userDto.getKeycloakId(),
                    userDto.getEmail(),
                    userDto.getFirstName(),
                    userDto.getLastName()
            );

            userProfile.setPhoneNumber(userDto.getPhoneNumber());
            userProfile.setCompany(userDto.getCompany());
            userProfile.setDepartment(userDto.getDepartment());
            userProfile.setPosition(userDto.getPosition());

            UserProfile savedProfile = userProfileRepository.save(userProfile);
            log.info("User profile created with id: {}", savedProfile.getId());
            return savedProfile;

        } catch (DuplicateResourceException | ValidationException e) {
            // Перебрасываем бизнес-исключения как есть
            throw e;
        } catch (Exception e) {
            log.error("Error creating user profile: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create user profile", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfile getUserProfileById(Long id) {
        try {
            return userProfileRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("UserProfile", "id", id));
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error retrieving user profile by id {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve user profile", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfile getUserProfileByKeycloakId(String keycloakId) {
        try {
            if (keycloakId == null || keycloakId.trim().isEmpty()) {
                throw new ValidationException("Keycloak ID cannot be null or empty");
            }

            return userProfileRepository.findByKeycloakId(keycloakId)
                    .orElseThrow(() -> new ResourceNotFoundException("UserProfile", "keycloakId", keycloakId));
        } catch (ResourceNotFoundException | ValidationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error retrieving user profile by keycloakId {}: {}", keycloakId, e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve user profile", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfile getUserProfileByEmail(String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                throw new ValidationException("Email cannot be null or empty");
            }

            return userProfileRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("UserProfile", "email", email));
        } catch (ResourceNotFoundException | ValidationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error retrieving user profile by email {}: {}", email, e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve user profile", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserProfile> getAllUserProfiles() {
        try {
            return userProfileRepository.findAll();
        } catch (Exception e) {
            log.error("Error retrieving all user profiles: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve user profiles", e);
        }
    }

    @Override
    @Transactional
    public UserProfile updateUserProfile(Long id, UserDto userDto) {
        try {
            // Валидация
            validateUserDto(userDto);

            // Поиск существующего профиля
            UserProfile existingProfile = getUserProfileById(id);

            // Проверка на конфликты email (если email изменился)
            if (!existingProfile.getEmail().equals(userDto.getEmail()) &&
                    userProfileRepository.existsByEmail(userDto.getEmail())) {
                throw new DuplicateResourceException("UserProfile", "email", userDto.getEmail());
            }

            // Обновление полей
            existingProfile.setEmail(userDto.getEmail());
            existingProfile.setFirstName(userDto.getFirstName());
            existingProfile.setLastName(userDto.getLastName());
            existingProfile.setPhoneNumber(userDto.getPhoneNumber());
            existingProfile.setCompany(userDto.getCompany());
            existingProfile.setDepartment(userDto.getDepartment());
            existingProfile.setPosition(userDto.getPosition());

            UserProfile updatedProfile = userProfileRepository.save(existingProfile);
            log.info("User profile updated with id: {}", id);
            return updatedProfile;

        } catch (ResourceNotFoundException | DuplicateResourceException | ValidationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error updating user profile with id {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to update user profile", e);
        }
    }

    @Override
    @Transactional
    public void deleteUserProfile(Long id) {
        try {
            if (!userProfileRepository.existsById(id)) {
                throw new ResourceNotFoundException("UserProfile", "id", id);
            }

            userProfileRepository.deleteById(id);
            log.info("User profile deleted with id: {}", id);

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error deleting user profile with id {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to delete user profile", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByKeycloakId(String keycloakId) {
        try {
            return userProfileRepository.existsByKeycloakId(keycloakId);
        } catch (Exception e) {
            log.error("Error checking existence by keycloakId {}: {}", keycloakId, e.getMessage(), e);
            throw new RuntimeException("Failed to check user profile existence", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        try {
            return userProfileRepository.existsByEmail(email);
        } catch (Exception e) {
            log.error("Error checking existence by email {}: {}", email, e.getMessage(), e);
            throw new RuntimeException("Failed to check user profile existence", e);
        }
    }

    private void validateUserDto(UserDto userDto) {
        if (userDto == null) {
            throw new ValidationException("UserDto cannot be null");
        }

        if (userDto.getKeycloakId() == null || userDto.getKeycloakId().trim().isEmpty()) {
            throw new ValidationException("Keycloak ID is required");
        }

        if (userDto.getEmail() == null || userDto.getEmail().trim().isEmpty()) {
            throw new ValidationException("Email is required");
        }

        // Простая валидация email
        if (!userDto.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new ValidationException("Invalid email format");
        }
    }
}
