package com.cafemanagement.cafemanagementbackend.order.entity;

import com.cafemanagement.cafemanagementbackend.order.enums.PhuongThucThanhToan;
import com.cafemanagement.cafemanagementbackend.order.enums.TrangThaiThanhToan;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString; // Thêm import này

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "thanh_toan")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ThanhToan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_don_hang", nullable = false)
    @ToString.Exclude // Quan trọng để tránh vòng lặp vô hạn khi debug/log
    private DonHang donHang;

    @Enumerated(EnumType.STRING)
    @Column(name = "phuong_thuc_thanh_toan", nullable = false)
    private PhuongThucThanhToan phuongThucThanhToan;

    @Column(name = "so_tien_thanh_toan", nullable = false)
    private BigDecimal soTienThanhToan;

    @Column(name = "thoi_gian_thanh_toan", nullable = false)
    private LocalDateTime thoiGianThanhToan;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai_thanh_toan", nullable = false)
    private TrangThaiThanhToan trangThaiThanhToan;

    @Column(name = "ma_giao_dich", nullable = true) // <-- Cho phép null cho các phương thức thủ công
    private String maGiaoDich;
}