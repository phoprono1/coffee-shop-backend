package com.cafemanagement.cafemanagementbackend.menu.repository;

import com.cafemanagement.cafemanagementbackend.menu.entity.NguyenVatLieu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NguyenVatLieuRepository extends JpaRepository<NguyenVatLieu, Long> {
    Optional<NguyenVatLieu> findByTenNguyenLieu(String tenNguyenLieu);
}
