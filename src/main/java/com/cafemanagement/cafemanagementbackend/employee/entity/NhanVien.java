package com.cafemanagement.cafemanagementbackend.employee.entity;

import com.cafemanagement.cafemanagementbackend.employee.enums.ChucVu;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "nhan_vien")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NhanVien {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten", nullable = false)
    private String ten;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "sdt")
    private String sdt;

    @Enumerated(EnumType.STRING)
    @Column(name = "chuc_vu", nullable = false)
    private ChucVu chucVu;

    @Column(name = "ngay_vao_lam")
    private LocalDate ngayVaoLam;

    @Column(name = "luong_co_ban")
    private BigDecimal luongCoBan;

    @ToString.Exclude
    @Column(name = "mat_khau", nullable = false)
    private String matKhau;

    @OneToMany(mappedBy = "nhanVien", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LichLamViec> lichLamViecs;

}
