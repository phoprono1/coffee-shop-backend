package com.cafemanagement.cafemanagementbackend.employee.entity;

import com.cafemanagement.cafemanagementbackend.employee.enums.TrangThaiChamCong;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime; // Đổi từ LocalTime sang LocalDateTime

@Entity
@Table(name = "cham_cong", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id_nhan_vien", "id_lich_lam_viec", "thoi_gian_vao"}) // Ngăn chặn check-in trùng lặp hoàn toàn
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChamCong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nhan_vien", nullable = false)
    private NhanVien nhanVien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lich_lam_viec", nullable = false)
    private LichLamViec lichLamViec;

    @Column(name = "thoi_gian_vao", nullable = false)
    private LocalDateTime thoiGianVao; // Đổi sang LocalDateTime

    @Column(name = "thoi_gian_ra") // nullable = true là đúng
    private LocalDateTime thoiGianRa; // Đổi sang LocalDateTime

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai_cham_cong")
    private TrangThaiChamCong trangThaiChamCong;
}