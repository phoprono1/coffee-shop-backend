package com.cafemanagement.cafemanagementbackend.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String email;
    private String chucVu; // Chức vụ của người dùng
    private Long nhanVienId;
}