package com.cafemanagement.cafemanagementbackend.employee.repository;

import com.cafemanagement.cafemanagementbackend.employee.entity.ChamCong;
import com.cafemanagement.cafemanagementbackend.employee.entity.LichLamViec;
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

@Repository
public interface ChamCongRepository extends JpaRepository<ChamCong, Long> {
    // Tìm bản ghi chấm công đang mở (thoiGianRa is null) cho một nhân viên và một lịch làm việc cụ thể
    Optional<ChamCong> findByNhanVienAndLichLamViecAndThoiGianRaIsNull(NhanVien nhanVien, LichLamViec lichLamViec);

    // Ví dụ đơn giản:
     Optional<ChamCong> findByNhanVienAndThoiGianRaIsNullAndLichLamViec_Ngay(NhanVien nhanVien, LocalDate ngay);

    // Tìm tất cả bản ghi chấm công của một nhân viên trong một khoảng thời gian
    List<ChamCong> findByNhanVienAndThoiGianVaoBetween(NhanVien nhanVien, LocalDateTime startDateTime, LocalDateTime endDateTime);

    Optional<ChamCong> findFirstByNhanVienAndLichLamViec_NgayOrderByThoiGianVaoDesc(NhanVien nhanVien, LocalDate ngay);

}