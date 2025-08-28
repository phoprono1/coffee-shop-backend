package com.cafemanagement.cafemanagementbackend.inventory.repository;

import com.cafemanagement.cafemanagementbackend.inventory.entity.ChiTietPhieuNhapKho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChiTietPhieuNhapKhoRepository extends JpaRepository<ChiTietPhieuNhapKho, Long> {
    List<ChiTietPhieuNhapKho> findByPhieuNhapKhoId(Long phieuNhapKhoId);
    List<ChiTietPhieuNhapKho> findByNguyenVatLieuId(Long nguyenVatLieuId);
}