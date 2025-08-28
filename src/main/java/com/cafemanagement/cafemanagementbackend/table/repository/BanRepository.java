package com.cafemanagement.cafemanagementbackend.table.repository;

import com.cafemanagement.cafemanagementbackend.table.entity.Ban;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List; // Thêm nếu bạn cần tìm theo vị trí hoặc trạng thái

@Repository
public interface BanRepository extends JpaRepository<Ban, Long> {
    // Có thể thêm các phương thức tìm kiếm hữu ích khác
    Optional<Ban> findBySoBan(String soBan);
    List<Ban> findByViTri(String viTri);
}