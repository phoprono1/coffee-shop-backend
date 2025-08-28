package com.cafemanagement.cafemanagementbackend.employee.repository;

import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NhanVienRepository extends JpaRepository<NhanVien, Long> {
    Optional<NhanVien> findByEmail(String email);
}
