package com.cafemanagement.cafemanagementbackend.inventory.repository;

import com.cafemanagement.cafemanagementbackend.inventory.entity.PhieuNhapKho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PhieuNhapKhoRepository extends JpaRepository<PhieuNhapKho, Long> {
    List<PhieuNhapKho> findByNhanVienNhapId(Long nhanVienId);
    List<PhieuNhapKho> findByNhaCungCapId(Long nhaCungCapId);
    List<PhieuNhapKho> findByNgayNhapBetween(LocalDate startDate, LocalDate endDate);
}