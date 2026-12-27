package com.samuelgarrote.taskmanager.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.samuelgarrote.taskmanager.dto.LoginRequest;
import com.samuelgarrote.taskmanager.dto.LoginResponse;
import com.samuelgarrote.taskmanager.dto.RegisterRequest;
import com.samuelgarrote.taskmanager.dto.RegisterResponse;
import com.samuelgarrote.taskmanager.exception.InvalidCredentialsException;
import com.samuelgarrote.taskmanager.exception.UserAlreadyExistsException;
import com.samuelgarrote.taskmanager.model.User;
import com.samuelgarrote.taskmanager.repository.UserRepository;
import com.samuelgarrote.taskmanager.security.JwtService;

@Service
public class AuthService {
  private final UserRepository userRepository;
  private final JwtService jwtService;
  private final PasswordEncoder passwordEncoder;

  AuthService(UserRepository userRepository, JwtService jwtService, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.jwtService = jwtService;
    this.passwordEncoder = passwordEncoder;
  }

  public RegisterResponse register(RegisterRequest request) {
    if (userRepository.findByUsername(request.username()).isPresent()) {
      throw new UserAlreadyExistsException();
    }
    String hashedPassword = passwordEncoder.encode(request.password());
    User savedUser = userRepository.save(new User(request.username(), hashedPassword));
    return new RegisterResponse(savedUser.getId(), savedUser.getUsername());
  }

  public LoginResponse login(LoginRequest request) {
    User user = userRepository.findByUsername(request.username())
        .orElseThrow(() -> new InvalidCredentialsException());

    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
      throw new InvalidCredentialsException();
    }

    String token = jwtService.generateToken(user.getUsername());
    return new LoginResponse(token);
  }
}
