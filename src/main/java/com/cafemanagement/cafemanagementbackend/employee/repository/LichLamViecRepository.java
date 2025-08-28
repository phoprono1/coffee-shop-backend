package com.cafemanagement.cafemanagementbackend.employee.repository;

import com.cafemanagement.cafemanagementbackend.employee.entity.CaLamViec;
import com.cafemanagement.cafemanagementbackend.employee.entity.LichLamViec;
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.enums.TrangThaiLichLamViec;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LichLamViecRepository extends JpaRepository<LichLamViec, Long> {
    Optional<LichLamViec> findByNhanVienAndNgay(NhanVien nhanVien, LocalDate ngay);

    List<LichLamViec> findByNhanVienId(Long nhanVienId);

    Optional<LichLamViec> findByNhanVienAndNgayAndCaLamViec(NhanVien nhanVien, LocalDate ngay, CaLamViec caLamViec);

    // Tìm lịch trống (chưa có nhân viên) với trạng thái cụ thể
    List<LichLamViec> findByNhanVienIsNullAndTrangThaiLichLamViec(TrangThaiLichLamViec trangThai);

    List<LichLamViec> findAllByNgay(LocalDate ngay);

    List<LichLamViec> findAllByNhanVien(NhanVien nhanVien);
}
