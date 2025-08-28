package com.cafemanagement.cafemanagementbackend.order.repository;

import com.cafemanagement.cafemanagementbackend.order.entity.KhuyenMai;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface KhuyenMaiRepository extends JpaRepository<KhuyenMai, Long> {
    Optional<KhuyenMai> findByTenKhuyenMai(String tenKhuyenMai); // Để kiểm tra tên khuyến mãi duy nhất

    // Tìm các khuyến mãi đang hoạt động vào một ngày cụ thể (cho việc áp dụng)
    List<KhuyenMai> findByNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqualAndTrangThaiKichHoatTrue(LocalDate ngayHienTaiChoNgayBatDau, LocalDate ngayHienTaiChoNgayKetThuc);
    // Có thể thêm các phương thức khác để tìm kiếm/lọc khuyến mãi nếu cần
}