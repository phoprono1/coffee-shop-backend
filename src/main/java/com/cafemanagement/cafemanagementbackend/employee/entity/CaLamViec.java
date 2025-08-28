package com.cafemanagement.cafemanagementbackend.employee.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime; // Thêm import này
import java.util.List; // Thêm import này

@Entity
@Table(name = "ca_lam_viec")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaLamViec {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // CaLamViec ID có thể là Integer

    @Column(name = "ten_ca", nullable = false, unique = true) // Tên ca làm việc nên là duy nhất
    private String tenCa;

    @Column(name = "gio_bat_dau", nullable = false)
    private LocalTime gioBatDau;

    @Column(name = "gio_ket_thuc", nullable = false)
    private LocalTime gioKetThuc;

    // Mối quan hệ một-nhiều với LichLamViec
    // mappedBy trỏ tới tên thuộc tính của CaLamViec trong class LichLamViec
    @OneToMany(mappedBy = "caLamViec", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LichLamViec> lichLamViecs;
}