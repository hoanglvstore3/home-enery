package com.myproject.user_service.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.myproject.user_service.dto.UserDto;
import com.myproject.user_service.entity.User;
import com.myproject.user_service.exception.DuplicateResourceException;
import com.myproject.user_service.exception.ResourceNotFoundException;
import com.myproject.user_service.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserDto createUser(UserDto userDto) {
        log.info("Creating user: {}", userDto);
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + userDto.getEmail());
        }
        final User createdUser = User.builder()
                .name(userDto.getName())
                .surname(userDto.getSurname())
                .email(userDto.getEmail())
                .address(userDto.getAddress())
                .alerting(Boolean.TRUE.equals(userDto.getAlearting()))
                .energyAlertingThreshold(
                        userDto.getEnergyAlertingThreshold() != null ? userDto.getEnergyAlertingThreshold() : 0.0)
                .build();

        final User saved = userRepository.save(createdUser);
        return toDto(saved);
    }

    public UserDto getUserById(Long id) {
        log.info("Getting user by id: {}", id);
        return userRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public List<UserDto> getAllUsers() {
        log.info("Getting all users");
        return userRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public UserDto updateUser(Long id, UserDto userDto) {
        log.info("Updating user id {}: {}", id, userDto);
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (userDto.getEmail() != null && userRepository.existsByEmailAndIdNot(userDto.getEmail(), id)) {
            throw new DuplicateResourceException("Email already exists: " + userDto.getEmail());
        }

        if (userDto.getName() != null) {
            existingUser.setName(userDto.getName());
        }
        if (userDto.getSurname() != null) {
            existingUser.setSurname(userDto.getSurname());
        }
        if (userDto.getEmail() != null) {
            existingUser.setEmail(userDto.getEmail());
        }
        if (userDto.getAddress() != null) {
            existingUser.setAddress(userDto.getAddress());
        }
        if (userDto.getAlearting() != null) {
            existingUser.setAlerting(userDto.getAlearting());
        }
        if (userDto.getEnergyAlertingThreshold() != null) {
            existingUser.setEnergyAlertingThreshold(userDto.getEnergyAlertingThreshold());
        }

        return toDto(userRepository.save(existingUser));
    }

    public void deleteUser(Long id) {
        log.info("Deleting user by id: {}", id);
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    private UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .surname(user.getSurname())
                .email(user.getEmail())
                .address(user.getAddress())
                .alearting(user.isAlerting())
                .energyAlertingThreshold(user.getEnergyAlertingThreshold())
                .build();
    }
}
