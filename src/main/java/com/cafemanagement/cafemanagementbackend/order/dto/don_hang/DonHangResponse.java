package com.cafemanagement.cafemanagementbackend.order.dto.don_hang;

import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienResponse;
import com.cafemanagement.cafemanagementbackend.order.dto.chi_tiet_don_hang.ChiTietDonHangResponse;
import com.cafemanagement.cafemanagementbackend.order.dto.khuyen_mai.KhuyenMaiResponse; // <-- Thêm import này
import com.cafemanagement.cafemanagementbackend.order.dto.thanh_toan.ThanhToanResponse;
import com.cafemanagement.cafemanagementbackend.table.dto.ban.BanResponse;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DonHangResponse {
    private Long id;
    private BanResponse ban;
    private NhanVienResponse nhanVienTao;
    private LocalDateTime thoiGianTao;
    private LocalDateTime thoiGianCapNhat;
    private BigDecimal tongTienTruocKhuyenMai;
    private BigDecimal tongTienThanhToan;
    private String trangThaiDonHang;

    private KhuyenMaiResponse khuyenMai; // <-- Thêm trường khuyến mãi

    private List<ChiTietDonHangResponse> chiTietDonHangs;
    private List<ThanhToanResponse> thanhToans;
}