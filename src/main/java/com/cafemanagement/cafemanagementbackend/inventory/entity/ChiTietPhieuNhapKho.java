package com.cafemanagement.cafemanagementbackend.inventory.entity;

import com.cafemanagement.cafemanagementbackend.menu.entity.NguyenVatLieu;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "chi_tiet_phieu_nhap_kho")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChiTietPhieuNhapKho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_phieu_nhap_kho", nullable = false)
    private PhieuNhapKho phieuNhapKho;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nguyen_vat_lieu", nullable = false)
    private NguyenVatLieu nguyenVatLieu;

    @Column(name = "so_luong_nhap", nullable = false)
    private BigDecimal soLuongNhap;

    @Column(name = "don_gia_nhap", nullable = false)
    private BigDecimal donGiaNhap;
}
