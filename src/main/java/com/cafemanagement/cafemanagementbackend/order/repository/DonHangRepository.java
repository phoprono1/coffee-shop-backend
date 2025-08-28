package com.cafemanagement.cafemanagementbackend.order.repository;

import com.cafemanagement.cafemanagementbackend.order.entity.DonHang;
import com.cafemanagement.cafemanagementbackend.order.enums.TrangThaiDonHang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DonHangRepository extends JpaRepository<DonHang, Long> {
    // Có thể thêm các phương thức tìm kiếm cụ thể nếu cần, ví dụ:
     List<DonHang> findByNhanVienTaoId(Long nhanVienId);
     List<DonHang> findByTrangThaiDonHang(TrangThaiDonHang trangThai);
     Optional<DonHang> findByBanIdAndTrangThaiDonHangNot(Long banId, TrangThaiDonHang trangThai); // Tìm đơn hàng chưa hoàn tất cho một bàn
    List<DonHang> findByThoiGianTaoBetweenAndTrangThaiDonHang(LocalDateTime startDate, LocalDateTime endDate, TrangThaiDonHang trangThaiDonHang);
}