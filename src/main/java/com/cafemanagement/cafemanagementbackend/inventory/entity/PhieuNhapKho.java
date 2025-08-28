package com.cafemanagement.cafemanagementbackend.inventory.entity;

import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString; // Thêm import này

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "phieu_nhap_kho")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PhieuNhapKho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nha_cung_cap", nullable = false)
    private NhaCungCap nhaCungCap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nhan_vien_nhap", nullable = false) // Đổi tên cột cho rõ ràng
    private NhanVien nhanVienNhap; // Đổi tên biến cho rõ ràng

    @Column(name = "ngay_nhap", nullable = false) // Ngày nhập không thể null
    private LocalDate ngayNhap;

    @Column(name = "tong_tien_nhap", nullable = false) // Tổng tiền nhập không thể null
    private BigDecimal tongTienNhap;

    @Column(name = "ghi_chu") // Ghi chú có thể null
    private String ghiChu;

    // Mối quan hệ một-nhiều với ChiTietPhieuNhapKho
    @OneToMany(mappedBy = "phieuNhapKho", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<ChiTietPhieuNhapKho> chiTietPhieuNhapKhos = new ArrayList<>(); // Khởi tạo để tránh NPE
}