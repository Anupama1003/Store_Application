package com.gd.store_application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.gd.store_application.dto.UserLoginDTO;
import com.gd.store_application.dto.UserRegistrationDTO;
import com.gd.store_application.exceptions.InvalidCredentialsException;
import com.gd.store_application.exceptions.UserAlreadyExistsException;
import com.gd.store_application.model.User;
import com.gd.store_application.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepository;

    @InjectMocks private UserServiceImpl userService;

    private UserRegistrationDTO registrationDTO;
    private UserLoginDTO loginDTO;

    @BeforeEach
    void setUp() {
        registrationDTO = new UserRegistrationDTO("test@example.com", "password123");
        loginDTO = new UserLoginDTO("test@example.com", "password123");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext(); // Prevent context leaking between tests
    }

    @Test
    void testRegister_Success() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        userService.register(registrationDTO);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals("test@example.com", savedUser.getEmail());
        assertNotNull(savedUser.getSalt());
        assertNotNull(savedUser.getPassword());
        assertNotEquals("password123", savedUser.getPassword());
    }

    @Test
    void testRegister_UserAlreadyExists() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(new User()));

        assertThrows(UserAlreadyExistsException.class, () -> userService.register(registrationDTO));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLogin_Success() throws Exception {
        String fakeSalt = Base64.getEncoder().encodeToString("randomSaltBytes".getBytes());
        String expectedHash = generateTestHash("password123", fakeSalt);

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setSalt(fakeSalt);
        user.setPassword(expectedHash);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));

        // Act: No session parameter anymore!
        userService.login(loginDTO);

        // Assert: Verify the SecurityContextHolder was populated
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(
                "test@example.com",
                SecurityContextHolder.getContext().getAuthentication().getPrincipal());
    }

    @Test
    void testLogin_InvalidCredentials_WrongPassword() throws Exception {
        String fakeSalt = Base64.getEncoder().encodeToString("randomSaltBytes".getBytes());
        String expectedHash = generateTestHash("password123", fakeSalt);

        User user = new User();
        user.setEmail("test@example.com");
        user.setSalt(fakeSalt);
        user.setPassword(expectedHash);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));

        UserLoginDTO wrongLoginDTO = new UserLoginDTO("test@example.com", "wrongPassword");

        assertThrows(InvalidCredentialsException.class, () -> userService.login(wrongLoginDTO));
    }

    @Test
    void testLogin_UserNotFound() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> userService.login(loginDTO));
    }

    private String generateTestHash(String plainTextPassword, String salt) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(Base64.getDecoder().decode(salt));
        byte[] hashedBytes = md.digest(plainTextPassword.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hashedBytes);
    }
}
