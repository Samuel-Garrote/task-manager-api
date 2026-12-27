package com.samuelgarrote.taskmanager.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.samuelgarrote.taskmanager.dto.LoginRequest;
import com.samuelgarrote.taskmanager.dto.LoginResponse;
import com.samuelgarrote.taskmanager.dto.RegisterRequest;
import com.samuelgarrote.taskmanager.exception.InvalidCredentialsException;
import com.samuelgarrote.taskmanager.exception.UserAlreadyExistsException;
import com.samuelgarrote.taskmanager.model.User;
import com.samuelgarrote.taskmanager.repository.UserRepository;
import com.samuelgarrote.taskmanager.security.JwtService;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
  @Mock
  private UserRepository userRepository;
  @Mock
  private JwtService jwtService;
  @Mock
  private PasswordEncoder passwordEncoder;

  @InjectMocks
  private AuthService authService;

  @Test
  void shouldNotRegisterRepeatedUsername() {
    when(userRepository.findByUsername("ana")).thenReturn(Optional.of(new User("ana", "hashed")));

    assertThatThrownBy(() -> authService.register(new RegisterRequest("ana", "password1")))
        .isInstanceOf(UserAlreadyExistsException.class);

    verify(userRepository, never()).save(any());
  }

  @Test
  void shouldReturnTokenWhenLoginIsCorrect() {
    when(userRepository.findByUsername("ana")).thenReturn(Optional.of(new User("ana", "hashed")));
    when(passwordEncoder.matches("password1", "hashed")).thenReturn(true);
    when(jwtService.generateToken("ana")).thenReturn("token");

    LoginResponse result = authService.login(new LoginRequest("ana", "password1"));

    assertThat(result.token()).isEqualTo("token");
  }

  @Test
  void shouldNotLoginWithWrongPassword() {
    when(userRepository.findByUsername("ana")).thenReturn(Optional.of(new User("ana", "hashed")));
    when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

    assertThatThrownBy(() -> authService.login(new LoginRequest("ana", "wrong")))
        .isInstanceOf(InvalidCredentialsException.class);
  }
}
