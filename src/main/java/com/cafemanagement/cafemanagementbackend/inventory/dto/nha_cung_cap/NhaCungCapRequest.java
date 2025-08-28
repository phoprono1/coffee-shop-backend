package com.cafemanagement.cafemanagementbackend.inventory.dto.nha_cung_cap;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NhaCungCapRequest {
    @NotBlank(message = "Tên nhà cung cấp không được để trống")
    private String tenNhaCungCap;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String diaChi;

    @NotBlank(message = "Số điện thoại không được để trống")
    private String soDienThoai;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    private String email;
}