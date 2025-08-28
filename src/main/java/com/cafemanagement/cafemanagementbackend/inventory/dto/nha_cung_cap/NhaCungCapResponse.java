package com.cafemanagement.cafemanagementbackend.inventory.dto.nha_cung_cap;

import lombok.Data;

@Data
public class NhaCungCapResponse {
    private Long id;
    private String tenNhaCungCap;
    private String diaChi;
    private String soDienThoai;
    private String email;
}