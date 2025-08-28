package com.cafemanagement.cafemanagementbackend.order.dto.thanh_toan;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ThanhToanResponse {
    private Long id;
    // Không cần DonHangResponse ở đây để tránh vòng lặp vô hạn và dữ liệu lặp
    private String phuongThucThanhToan; // Tên của enum
    private BigDecimal soTienThanhToan;
    private LocalDateTime thoiGianThanhToan;
    private String trangThaiThanhToan; // Tên của enum
    private String maGiaoDich;
}