package com.gd.store_application.service;

import com.gd.store_application.dto.UserLoginDTO;
import com.gd.store_application.dto.UserRegistrationDTO;
import com.gd.store_application.exceptions.InvalidCredentialsException;
import com.gd.store_application.exceptions.UserAlreadyExistsException;
import com.gd.store_application.model.User;
import com.gd.store_application.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public void register(UserRegistrationDTO userRegistrationDTO) {
        userRepository
                .findByEmail(userRegistrationDTO.email())
                .ifPresent(
                        x -> {
                            throw new UserAlreadyExistsException(
                                    "User already exists with username "
                                            + userRegistrationDTO.email());
                        });

        User user = new User();
        user.setEmail(userRegistrationDTO.email());

        // 1. Generate a random salt
        String salt = generateSalt();

        // 2. Hash the password combined with the salt
        String hashedPassword = hashPassword(userRegistrationDTO.password(), salt);

        // 3. Save BOTH the hashed password and the unique salt to the database
        user.setPassword(hashedPassword);
        user.setSalt(salt);

        userRepository.save(user);
    }

    @Override
    public void login(UserLoginDTO userLoginDTO) {

        User user =
                userRepository
                        .findByEmail(userLoginDTO.email())
                        .orElseThrow(
                                () ->
                                        new InvalidCredentialsException(
                                                "userName or password is incorrect"));

        // 1. Get the user's specific salt from the database
        String userSalt = user.getSalt();

        // 2. Hash the incoming plain-text password using that same salt
        String hashedAttempt = hashPassword(userLoginDTO.password(), userSalt);

        // 3. Compare the hashes
        if (!hashedAttempt.equals(user.getPassword())) {
            throw new InvalidCredentialsException("userName or password is incorrect");
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    private String hashPassword(String plainTextPassword, String salt) {
        try {

            MessageDigest md = MessageDigest.getInstance("SHA-256");

            md.update(Base64.getDecoder().decode(salt));

            byte[] hashedBytes = md.digest(plainTextPassword.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(hashedBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }
}
