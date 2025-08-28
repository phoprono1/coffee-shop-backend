package com.cafemanagement.cafemanagementbackend.order.entity;

import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.order.enums.TrangThaiDonHang; // Đảm bảo enum này tồn tại
import com.cafemanagement.cafemanagementbackend.table.entity.Ban;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString; // Thêm nếu muốn dùng ToString.Exclude

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List; // Thêm nếu có OneToMany với ChiTietDonHang, ThanhToan

@Entity
@Table(name = "don_hang")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DonHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ban", nullable = true) // <-- QUAN TRỌNG: Cho phép null nếu chưa có bàn
    private Ban ban;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nhan_vien_tao", nullable = false) // Đổi tên cột cho rõ ràng hơn
    private NhanVien nhanVienTao; // Đổi tên biến cho rõ ràng hơn

    @Column(name = "thoi_gian_tao", nullable = false)
    private LocalDateTime thoiGianTao;

    @Column(name = "thoi_gian_cap_nhat", nullable = false)
    private LocalDateTime thoiGianCapNhat;

    @Column(name = "tong_tien_truoc_khuyen_mai",  nullable = false)
    private BigDecimal tongTienTruocKhuyenMai;

    @Column(name = "tong_tien_thanh_toan",  nullable = false)
    private BigDecimal tongTienThanhToan;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai_don_hang", nullable = false)
    private TrangThaiDonHang trangThaiDonHang;

    // Mối quan hệ với ChiTietDonHang (Order Items)
    // Một đơn hàng có nhiều chi tiết đơn hàng
    @OneToMany(mappedBy = "donHang", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude // Quan trọng để tránh StackOverflowError
    private List<ChiTietDonHang> chiTietDonHangs;

    // Mối quan hệ với ThanhToan
    // Một đơn hàng có thể có nhiều giao dịch thanh toán (ví dụ: thanh toán một phần)
    // Hoặc nếu chỉ có 1 giao dịch duy nhất, dùng @OneToOne và thêm unique = true vào join column của ThanhToan
    @OneToMany(mappedBy = "donHang", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<ThanhToan> thanhToans = new ArrayList<>(); // Khởi tạo để tránh NullPointerException

    // Chưa làm, phát triển sau
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_khuyen_mai", nullable = true) // <-- Thêm trường khuyến mãi
    private KhuyenMai khuyenMai;
}