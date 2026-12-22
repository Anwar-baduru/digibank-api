package com.anwar.digibankapi.controller;

import com.anwar.digibankapi.dto.*;
import com.anwar.digibankapi.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/employee/signup")
    public ResponseEntity<AuthResponse> registerEmployee(@Valid @RequestBody EmployeeSignupRequest request)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerEmployee(request));
    }

    @PostMapping("/client/verify-account")
    public ResponseEntity<ClientAccountVerifyResponse> verifyClientAccount(@Valid @RequestBody ClientAccountVerifyRequest request)
    {
        return ResponseEntity.ok(authService.verifyClientAccount(request));
    }

    @PostMapping("/client/verify-otp")
    public ResponseEntity<ClientOtpVerifyResponse> verifyClientOtp(@Valid @RequestBody ClientOtpVerifyRequest request)
    {
        return ResponseEntity.ok(authService.verifyClientOtp(request));
    }

    @PostMapping("/client/signup")
    public ResponseEntity<AuthResponse> registerClient(@Valid @RequestBody ClientSignupRequest request)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerClient(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse)
    {
        return ResponseEntity.ok(authService.login(request, httpRequest, httpResponse));
    }
}
