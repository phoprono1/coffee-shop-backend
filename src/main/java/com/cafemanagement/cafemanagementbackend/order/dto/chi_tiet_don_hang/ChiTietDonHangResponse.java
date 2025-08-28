package com.cafemanagement.cafemanagementbackend.order.dto.chi_tiet_don_hang;

import com.cafemanagement.cafemanagementbackend.menu.dto.thuc_don.ThucDonResponse; // Import ThucDonResponse
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChiTietDonHangResponse {
    private Long id;
    // Không cần DonHangResponse ở đây để tránh vòng lặp vô hạn và dữ liệu lặp
    private ThucDonResponse thucDon; // DTO của món ăn/đồ uống
    private int soLuong;
    private BigDecimal giaBanTaiThoiDiem;
    private String ghiChuTuyChinh;
}