package com.cafemanagement.cafemanagementbackend.order.repository;

import com.cafemanagement.cafemanagementbackend.order.entity.ThanhToan;
import com.cafemanagement.cafemanagementbackend.order.enums.TrangThaiDonHang;
import com.cafemanagement.cafemanagementbackend.order.enums.TrangThaiThanhToan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ThanhToanRepository extends JpaRepository<ThanhToan, Long> {
    List<ThanhToan> findByDonHangId(Long donHangId);
    List<ThanhToan> findByThoiGianThanhToanBetweenAndTrangThaiThanhToan(LocalDateTime startDate, LocalDateTime endDate, TrangThaiThanhToan trangThaiThanhToan);
}