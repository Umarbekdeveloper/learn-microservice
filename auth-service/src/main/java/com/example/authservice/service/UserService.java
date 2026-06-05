package com.example.authservice.service;

import com.example.authservice.dto.request.RegisterRequest;
import com.example.authservice.entity.*;
import com.example.authservice.repository.RoleRepository;
import com.example.authservice.repository.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public User register(RegisterRequest dto) {

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new RuntimeException("USER role not found"));

        User user = new User();

        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(
                passwordEncoder.encode(dto.getPassword())
        );

        user.getRoles().add(userRole);

        return userRepository.save(user);
    }

    public User findByUsername(String username) {

        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }
}