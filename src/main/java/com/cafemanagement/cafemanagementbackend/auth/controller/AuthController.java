package com.cafemanagement.cafemanagementbackend.auth.controller;

import com.cafemanagement.cafemanagementbackend.auth.dto.LoginRequest;
import com.cafemanagement.cafemanagementbackend.auth.dto.LoginResponse;
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import com.cafemanagement.cafemanagementbackend.security.JwtUtil;
import com.cafemanagement.cafemanagementbackend.security.NhanVienUserDetailsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Xác thực (Authentication)", description = "API cho phép người dùng đăng nhập và lấy JWT.")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final NhanVienUserDetailsService userDetailsService;
    private final NhanVienRepository nhanVienRepository; // <-- THÊM REPOSITORY


    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, NhanVienUserDetailsService userDetailsService,  NhanVienRepository nhanVienRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.nhanVienRepository = nhanVienRepository; // <-- THÊM REPOSITORY
    }

    @Operation(summary = "Đăng nhập người dùng và nhận JWT")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getEmail());
        final String jwt = jwtUtil.generateToken(userDetails);

        String chucVu = userDetails.getAuthorities().stream()
                .filter(a->a.getAuthority().startsWith("ROLE_"))
                .findFirst()
                .map(a-> a.getAuthority().substring(5))
                .orElse("UNKNOWN");

        NhanVien nhanVien = nhanVienRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("Lỗi không đồng bộ: Không tìm thấy nhân viên sau khi đã xác thực."));

        Long nhanVienId = nhanVien.getId();

        return ResponseEntity.ok(new LoginResponse(jwt, userDetails.getUsername(), chucVu, nhanVienId));
    }
}