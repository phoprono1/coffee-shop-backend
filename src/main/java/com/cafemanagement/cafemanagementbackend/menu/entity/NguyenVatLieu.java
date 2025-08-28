package com.cafemanagement.cafemanagementbackend.menu.entity;

import com.cafemanagement.cafemanagementbackend.inventory.entity.ChiTietPhieuNhapKho;
import com.cafemanagement.cafemanagementbackend.menu.enums.DonViTinh; // Enum cho đơn vị tính
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString; // Thêm import này

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "nguyen_vat_lieu")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NguyenVatLieu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_nguyen_lieu", nullable = false, unique = true)
    private String tenNguyenLieu;

    @Enumerated(EnumType.STRING)
    @Column(name = "don_vi_tinh", nullable = false)
    private DonViTinh donViTinh;

    @Column(name = "so_luong_ton_hien_tai", nullable = false)
    private BigDecimal soLuongTonHienTai;

    @Column(name = "muc_canh_bao_ton_kho", nullable = false)
    private BigDecimal mucCanhBaoTonKho;

    // Mối quan hệ một-nhiều với CongThuc
    @OneToMany(mappedBy = "nguyenVatLieu", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<CongThuc> congThucs = new ArrayList<>(); // Quan trọng cho việc trừ kho

    // Mối quan hệ một-nhiều với ChiTietPhieuNhapKho
    @OneToMany(mappedBy = "nguyenVatLieu", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<ChiTietPhieuNhapKho> chiTietPhieuNhapKhos = new ArrayList<>(); // Để biết đã nhập bao nhiêu
}