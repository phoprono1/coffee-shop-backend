package com.cafemanagement.cafemanagementbackend.menu.repository;

import com.cafemanagement.cafemanagementbackend.menu.entity.CongThuc;
import com.cafemanagement.cafemanagementbackend.menu.entity.NguyenVatLieu;
import com.cafemanagement.cafemanagementbackend.menu.entity.ThucDon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CongThucRepository extends JpaRepository<CongThuc, Long> {
    Optional<CongThuc> findByNguyenVatLieuId(Long nguyenVatLieuId); // <-- SỬA LỖI Ở ĐÂY
    List<CongThuc> findByThucDonId(Long thucDonId);
    Optional<CongThuc> findByThucDonAndNguyenVatLieu(ThucDon thucDon, NguyenVatLieu nguyenVatLieu);
}
