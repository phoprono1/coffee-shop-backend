package com.cafemanagement.cafemanagementbackend.inventory.repository;

import com.cafemanagement.cafemanagementbackend.inventory.entity.NhaCungCap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NhaCungCapRepository extends JpaRepository<NhaCungCap, Long> {
    Optional<NhaCungCap> findByTenNhaCungCap(String tenNhaCungCap);
    Optional<NhaCungCap> findByEmail(String email);
    Optional<NhaCungCap> findBySoDienThoai(String soDienThoai);
}