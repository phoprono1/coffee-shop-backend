// menu/dto/thuc_don/ThucDonResponse.java
package com.cafemanagement.cafemanagementbackend.menu.dto.thuc_don;

import com.cafemanagement.cafemanagementbackend.menu.dto.danh_muc.DanhMucResponse; // Import DanhMucResponse
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ThucDonResponse {
    private Long id;
    private String tenMon;
    private String moTa;
    private BigDecimal gia;
    private DanhMucResponse danhMuc; // <-- Thay LoaiMon bằng DanhMucResponse
    private String urlHinhAnh;
    private boolean khaDung;
}