package com.cafemanagement.cafemanagementbackend.order.entity; // Hoặc package riêng nếu bạn có module promotion riêng

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "khuyen_mai")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class KhuyenMai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_khuyen_mai", nullable = false, unique = true) // Tên khuyến mãi thường là duy nhất
    private String tenKhuyenMai;

    @Column(name = "mo_ta", nullable = true)
    private String moTa;

    @Column(name = "phan_tram_giam_gia", nullable = true)
    private BigDecimal phanTramGiamGia;

    @Column(name = "gia_tri_giam_co_dinh", nullable = true)
    private BigDecimal giaTriGiamGiaCoDinh;

    @Column(name = "gia_tri_toi_thieu_ap_dung", nullable = false)
    private BigDecimal giaTriToiThieuApDung;

    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDate ngayBatDau;

    @Column(name = "ngay_ket_thuc", nullable = false)
    private LocalDate ngayKetThuc;

    @Column(name = "trang_thai_kich_hoat", nullable = false) // QUAN TRỌNG: Thêm trường này
    private boolean trangThaiKichHoat;
}