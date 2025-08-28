// menu/repository/DanhMucRepository.java
package com.cafemanagement.cafemanagementbackend.menu.repository;

import com.cafemanagement.cafemanagementbackend.menu.entity.DanhMuc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DanhMucRepository extends JpaRepository<DanhMuc, Long> {
    Optional<DanhMuc> findByTenDanhMuc(String tenDanhMuc);
    // Có thể thêm các phương thức tìm kiếm khác nếu cần, ví dụ: findByTenDanhMucContainingIgnoreCase
}