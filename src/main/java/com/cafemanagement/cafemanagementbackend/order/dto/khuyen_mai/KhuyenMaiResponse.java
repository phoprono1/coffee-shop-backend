package com.cafemanagement.cafemanagementbackend.order.dto.khuyen_mai;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class KhuyenMaiResponse {
    private Long id;
    private String tenKhuyenMai;
    private String moTa;
    private BigDecimal phanTramGiamGia;
    private BigDecimal giaTriGiamGiaCoDinh;
    private BigDecimal giaTriToiThieuApDung;
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private boolean trangThaiKichHoat;
}