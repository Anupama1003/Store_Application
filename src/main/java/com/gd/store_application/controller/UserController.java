package com.gd.store_application.controller;

import com.gd.store_application.dto.LoginResponseDTO;
import com.gd.store_application.dto.UserLoginDTO;
import com.gd.store_application.dto.UserRegistrationDTO;
import com.gd.store_application.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/user/register")
    public ResponseEntity<Void> userRegistration(
            @Valid @RequestBody UserRegistrationDTO userRegistrationDTO) {
        userService.register(userRegistrationDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/user/login")
    public ResponseEntity<LoginResponseDTO> userLogin(
            @Valid @RequestBody UserLoginDTO userLoginDTO, HttpSession session) {
        userService.login(userLoginDTO);
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                SecurityContextHolder.getContext());
        return ResponseEntity.ok(new LoginResponseDTO("Login Successful", session.getId()));
    }
}
