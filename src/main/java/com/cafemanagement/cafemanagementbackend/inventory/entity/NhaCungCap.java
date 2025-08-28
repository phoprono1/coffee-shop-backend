package com.cafemanagement.cafemanagementbackend.inventory.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString; // Thêm import này

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "nha_cung_cap")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NhaCungCap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_nha_cung_cap", nullable = false, unique = true) // Tên nhà cung cấp nên là duy nhất
    private String tenNhaCungCap;

    @Column(name = "dia_chi", nullable = false)
    private String diaChi;

    @Column(name = "so_dien_thoai", nullable = false)
    private String soDienThoai;

    @Column(name = "email", nullable = false, unique = true) // Email nhà cung cấp nên là duy nhất
    private String email;

    // Mối quan hệ một-nhiều với PhieuNhapKho
    @OneToMany(mappedBy = "nhaCungCap", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude // Quan trọng để tránh StackOverflowError
    private List<PhieuNhapKho> phieuNhapKhos = new ArrayList<>(); // Khởi tạo để tránh NullPointerException
}