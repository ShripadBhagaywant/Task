package com.demo.sheet.task.controller;

import com.demo.sheet.task.service.JwtService;
import com.demo.sheet.task.dto.LoginRequest;
import com.demo.sheet.task.dto.TokenResponse;
import com.demo.sheet.task.exception.InvalidRequestException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final JwtService jwt;
    private final AuthenticationManager authenticationManager;
    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest request) {
        if (request == null || request.username() == null || request.username().isBlank() || request.password() == null || request.password().isBlank())
            throw new InvalidRequestException("username and password are required");
        var authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        return new TokenResponse("Bearer", jwt.create(authentication.getName()), 3600);
    }
}
