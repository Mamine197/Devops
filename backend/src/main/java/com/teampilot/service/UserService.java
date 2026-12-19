package com.teampilot.service;

import com.teampilot.dto.AuthDtos.UserDto;
import com.teampilot.dto.UserDtos.CreateUserRequest;
import com.teampilot.dto.UserDtos.UpdateUserRequest;
import com.teampilot.exception.BadRequestException;
import com.teampilot.exception.ResourceNotFoundException;
import com.teampilot.model.User;
import com.teampilot.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserDto> listUsers() {
        return userRepository.findAll().stream()
                .map(AuthService::toDto)
                .toList();
    }

    @Transactional
    public UserDto createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already in use: " + request.email());
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(true);
        return AuthService.toDto(userRepository.save(user));
    }

    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        user.setName(request.name());
        user.setRole(request.role());
        if (request.active() != null) {
            user.setActive(request.active());
        }
        return AuthService.toDto(userRepository.save(user));
    }

    @Transactional
    public UserDto toggleActive(Long id, boolean active) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        user.setActive(active);
        return AuthService.toDto(userRepository.save(user));
    }
}
