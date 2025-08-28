package com.cafemanagement.cafemanagementbackend.employee.service;

import com.cafemanagement.cafemanagementbackend.employee.dto.ca_lam_viec.CaLamViecResponse;
import com.cafemanagement.cafemanagementbackend.employee.dto.cham_cong.ChamCongResponse;
import com.cafemanagement.cafemanagementbackend.employee.dto.cham_cong.CheckInRequest; // Sử dụng CheckInRequest
import com.cafemanagement.cafemanagementbackend.employee.dto.lich_lam_viec.LichLamViecResponse;
import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienResponse;
import com.cafemanagement.cafemanagementbackend.employee.entity.CaLamViec;
import com.cafemanagement.cafemanagementbackend.employee.entity.ChamCong;
import com.cafemanagement.cafemanagementbackend.employee.entity.LichLamViec;
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.enums.TrangThaiChamCong;
import com.cafemanagement.cafemanagementbackend.employee.enums.TrangThaiLichLamViec; // Đảm bảo import đúng enum
import com.cafemanagement.cafemanagementbackend.employee.repository.ChamCongRepository;
import com.cafemanagement.cafemanagementbackend.employee.repository.LichLamViecRepository;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ChamCongService {
    private final ChamCongRepository chamCongRepository;
    private final NhanVienRepository nhanVienRepository;
    private final LichLamViecRepository lichLamViecRepository;

    public ChamCongService(ChamCongRepository chamCongRepository,
                           NhanVienRepository nhanVienRepository,
                           LichLamViecRepository lichLamViecRepository) {
        this.chamCongRepository = chamCongRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.lichLamViecRepository = lichLamViecRepository;
    }

    @Transactional
    public ChamCongResponse checkIn(CheckInRequest checkInRequest) {
        NhanVien nhanVien = nhanVienRepository.findById(checkInRequest.getNhanVienId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + checkInRequest.getNhanVienId()));

        // Bước 1: Tìm lịch làm việc đã DUYỆT của nhân viên cho ngày hôm nay
        LocalDate today = LocalDate.now();
        LichLamViec lichLamViec = lichLamViecRepository.findByNhanVienAndNgay(nhanVien, today)
                .orElseThrow(() -> new RuntimeException("Nhân viên " + nhanVien.getTen() + " không có lịch làm việc đã duyệt cho ngày hôm nay (" + today + ")."));

        // Kiểm tra trạng thái lịch làm việc phải là DUYET
        if (lichLamViec.getTrangThaiLichLamViec() != TrangThaiLichLamViec.DUYET) {
            throw new RuntimeException("Lịch làm việc của nhân viên " + nhanVien.getTen() + " vào ngày " + today + " chưa được duyệt. Trạng thái hiện tại: " + lichLamViec.getTrangThaiLichLamViec().name());
        }

        // Bước 2: Kiểm tra xem nhân viên đã check-in cho ca này hoặc có bản ghi đang mở nào không
        Optional<ChamCong> existingOpenChamCong = chamCongRepository.findByNhanVienAndLichLamViecAndThoiGianRaIsNull(nhanVien, lichLamViec);
        if (existingOpenChamCong.isPresent()) {
            throw new RuntimeException("Nhân viên " + nhanVien.getTen() + " đã chấm công vào cho lịch làm việc này và chưa chấm công ra.");
        }

        // Bước 3: Tạo bản ghi ChamCong mới
        ChamCong chamCong = new ChamCong();
        chamCong.setNhanVien(nhanVien);
        chamCong.setLichLamViec(lichLamViec);
        LocalDateTime checkInTime = LocalDateTime.now(); // Lấy thời gian hiện tại của server
        chamCong.setThoiGianVao(checkInTime);
        chamCong.setThoiGianRa(null); // Thời gian ra ban đầu là null

        // Bước 4: Xác định trạng thái chấm công (ON_TIME, LATE, EARLY)
        LocalTime scheduledStartTime = lichLamViec.getCaLamViec().getGioBatDau();
        LocalDateTime scheduledStartDateTime = today.atTime(scheduledStartTime);

        TrangThaiChamCong status;
        long minutesBefore = ChronoUnit.MINUTES.between(checkInTime, scheduledStartDateTime); // dương nếu checkIn trước, âm nếu sau
        long minutesAfter = ChronoUnit.MINUTES.between(scheduledStartDateTime, checkInTime); // dương nếu checkIn sau, âm nếu trước

        if (checkInTime.isBefore(scheduledStartDateTime.minusMinutes(15))) { // Sớm hơn 15 phút
            status = TrangThaiChamCong.SOM;
        } else if (checkInTime.isAfter(scheduledStartDateTime.plusMinutes(5))) { // Muộn hơn 5 phút
            status = TrangThaiChamCong.TRE;
        } else { // Trong khoảng +-
            status = TrangThaiChamCong.DUNG_GIO;
        }
        chamCong.setTrangThaiChamCong(status);

        ChamCong savedChamCong = chamCongRepository.save(chamCong);
        return mapToResponse(savedChamCong);
    }

    @Transactional
    public ChamCongResponse checkOut(Long nhanVienId) { // Nhận nhanVienId để tìm bản ghi đang mở
        NhanVien nhanVien = nhanVienRepository.findById(nhanVienId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + nhanVienId));

        LocalDate today = LocalDate.now();
        LichLamViec lichLamViec = lichLamViecRepository.findByNhanVienAndNgay(nhanVien, today)
                .orElseThrow(() -> new RuntimeException("Nhân viên " + nhanVien.getTen() + " không có lịch làm việc hôm nay để chấm công ra."));


        // Tìm bản ghi ChamCong đang mở của nhân viên cho lịch làm việc của ngày hôm nay
        ChamCong chamCongToUpdate = chamCongRepository.findByNhanVienAndLichLamViecAndThoiGianRaIsNull(nhanVien, lichLamViec)
                .orElseThrow(() -> new RuntimeException("Nhân viên " + nhanVien.getTen() + " chưa chấm công vào hoặc không có ca làm việc đang mở cho ngày hôm nay."));

        // Cập nhật thời gian ra
        LocalDateTime checkOutTime = LocalDateTime.now(); // Lấy thời gian hiện tại
        chamCongToUpdate.setThoiGianRa(checkOutTime);

        // Lưu bản ghi đã cập nhật
        ChamCong updatedChamCong = chamCongRepository.save(chamCongToUpdate);
        return mapToResponse(updatedChamCong);
    }

    // Các phương thức CRUD cơ bản khác cho ChamCong (tùy chọn, thường là Quản lý xem)
    public List<ChamCongResponse> getAllChamCong() {
        return chamCongRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public ChamCongResponse getChamCongById(Long id) {
        ChamCong chamCong = chamCongRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bản ghi chấm công với ID: " + id));
        return mapToResponse(chamCong);
    }

    public Optional<ChamCongResponse> getLatestTodayAttendance(Long nhanVienId) {
        NhanVien nhanVien = nhanVienRepository.findById(nhanVienId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + nhanVienId));

        return chamCongRepository.findFirstByNhanVienAndLichLamViec_NgayOrderByThoiGianVaoDesc(nhanVien, LocalDate.now())
                .map(this::mapToResponse);
    }

    // mapToResponse
    private ChamCongResponse mapToResponse(ChamCong chamCong) {
        ChamCongResponse response = new ChamCongResponse();
        response.setId(chamCong.getId());

        // Ánh xạ NhanVien của ChamCong (cấp cao nhất)
        NhanVienResponse chamCongNhanVienResponse = new NhanVienResponse();
        chamCongNhanVienResponse.setId(chamCong.getNhanVien().getId());
        chamCongNhanVienResponse.setTen(chamCong.getNhanVien().getTen());
        chamCongNhanVienResponse.setEmail(chamCong.getNhanVien().getEmail());
        chamCongNhanVienResponse.setSdt(chamCong.getNhanVien().getSdt());
        chamCongNhanVienResponse.setChucVu(chamCong.getNhanVien().getChucVu().name());
        chamCongNhanVienResponse.setNgayVaoLam(chamCong.getNhanVien().getNgayVaoLam());
        chamCongNhanVienResponse.setLuongCoBan(chamCong.getNhanVien().getLuongCoBan());
        response.setNhanVien(chamCongNhanVienResponse);

        LichLamViecResponse lichLamViecResponse = new LichLamViecResponse();
        lichLamViecResponse.setId(chamCong.getLichLamViec().getId());
        lichLamViecResponse.setNgay(chamCong.getLichLamViec().getNgay());
        lichLamViecResponse.setTrangThai(chamCong.getLichLamViec().getTrangThaiLichLamViec().name());
        lichLamViecResponse.setGhiChu(chamCong.getLichLamViec().getGhiChu());

        lichLamViecResponse.setNhanVien(chamCongNhanVienResponse);

        // Ánh xạ CaLamViec vào LichLamViecResponse của ChamCongResponse
        CaLamViecResponse caLamViecResponse = new CaLamViecResponse();
        caLamViecResponse.setId(chamCong.getLichLamViec().getCaLamViec().getId());
        caLamViecResponse.setTenCa(chamCong.getLichLamViec().getCaLamViec().getTenCa());
        caLamViecResponse.setGioBatDau(chamCong.getLichLamViec().getCaLamViec().getGioBatDau());
        caLamViecResponse.setGioKetThuc(chamCong.getLichLamViec().getCaLamViec().getGioKetThuc());
        lichLamViecResponse.setCaLamViec(caLamViecResponse); // Gán caLamViecResponse vào lichLamViecResponse

        response.setLichLamViec(lichLamViecResponse);

        response.setThoiGianVao(chamCong.getThoiGianVao());
        response.setThoiGianRa(chamCong.getThoiGianRa());
        response.setTrangThaiChamCong(chamCong.getTrangThaiChamCong().name());
        return response;
    }
}