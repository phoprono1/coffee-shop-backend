package com.cafemanagement.cafemanagementbackend.employee.service;

import com.cafemanagement.cafemanagementbackend.employee.dto.ca_lam_viec.CaLamViecResponse;
import com.cafemanagement.cafemanagementbackend.employee.dto.lich_lam_viec.LichLamViecRequest;
import com.cafemanagement.cafemanagementbackend.employee.dto.lich_lam_viec.LichLamViecResponse;
import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienResponse;
import com.cafemanagement.cafemanagementbackend.employee.entity.CaLamViec;
import com.cafemanagement.cafemanagementbackend.employee.entity.LichLamViec;
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.enums.TrangThaiLichLamViec;
import com.cafemanagement.cafemanagementbackend.employee.repository.CaLamViecRepository;
import com.cafemanagement.cafemanagementbackend.employee.repository.LichLamViecRepository;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LichLamViecService {
    private final LichLamViecRepository lichLamViecRepository;
    private final NhanVienRepository nhanVienRepository;
    private final CaLamViecRepository caLamViecRepository;

    public LichLamViecService(LichLamViecRepository lichLamViecRepository, NhanVienRepository nhanVienRepository, CaLamViecRepository caLamViecRepository) {
        this.lichLamViecRepository = lichLamViecRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.caLamViecRepository = caLamViecRepository;
    }

    // --- PHƯƠNG THỨC NÀY ĐỂ NHÂN VIÊN "ĐĂNG KÝ" (YÊU CẦU TẠO) LỊCH LÀM VIỆC ---
    @Transactional
    public LichLamViecResponse requestShiftRegistration(LichLamViecRequest lichLamViecRequest) {
        // Luôn tạo một LichLamViec mới khi nhân viên đăng ký
        LichLamViec lichLamViec = new LichLamViec();

        // Lấy đối tượng NhanVien từ DB bằng ID
        NhanVien nhanVien = nhanVienRepository.findById(lichLamViecRequest.getNhanVienId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + lichLamViecRequest.getNhanVienId()));
        // Lấy đối tượng CaLamViec từ DB bằng ID
        CaLamViec caLamViec = caLamViecRepository.findById(lichLamViecRequest.getCaLamViecId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca làm việc với ID: " + lichLamViecRequest.getCaLamViecId()));

        // Kiểm tra ràng buộc duy nhất: một nhân viên không thể có hai lịch làm việc (chờ duyệt/duyệt) trong cùng một ngày
        Optional<LichLamViec> existingScheduleForEmployee = lichLamViecRepository.findByNhanVienAndNgay(nhanVien, lichLamViecRequest.getNgay());
        if (existingScheduleForEmployee.isPresent()) {
            throw new RuntimeException("Nhân viên " + nhanVien.getTen() + " đã có lịch làm việc vào ngày " + lichLamViecRequest.getNgay() + ".");
        }

        lichLamViec.setNhanVien(nhanVien);
        lichLamViec.setCaLamViec(caLamViec);
        lichLamViec.setNgay(lichLamViecRequest.getNgay());
        try {
            TrangThaiLichLamViec trangThai = TrangThaiLichLamViec.valueOf(lichLamViecRequest.getTrangThai().toUpperCase());
            lichLamViec.setTrangThaiLichLamViec(trangThai);
        } catch (Exception e) {
            // Nếu có lỗi hoặc frontend không gửi, đặt trạng thái mặc định
            lichLamViec.setTrangThaiLichLamViec(TrangThaiLichLamViec.DANG_KY);
        }
        lichLamViec.setGhiChu(lichLamViecRequest.getGhiChu());

        LichLamViec savedLichLamViec = lichLamViecRepository.save(lichLamViec);
        return mapToResponse(savedLichLamViec);
    }

    public List<LichLamViecResponse> getAllLichLamViec() {
        return lichLamViecRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public LichLamViecResponse getLichLamViecById(Long id) {
        LichLamViec lichLamViec = lichLamViecRepository.findById(id).orElseThrow(()-> new RuntimeException("Không tìm thấy lịch làm việc với ID: " + id));
        return mapToResponse(lichLamViec);
    }

    public List<LichLamViecResponse> getLichLamViecByNhanVienId(Long nhanVienId) {
        return lichLamViecRepository.findByNhanVienId(nhanVienId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // --- PHƯƠNG THỨC NÀY ĐỂ QUẢN LÝ CẬP NHẬT THÔNG TIN CỦA LỊCH LÀM VIỆC (KHÔNG PHẢI TRẠNG THÁI) ---
    // Ví dụ: sửa ghi chú, hoặc nếu cho phép, sửa ca làm việc (nhưng cần cẩn thận với nghiệp vụ)
    @Transactional
    public LichLamViecResponse updateLichLamViecByManager(Long id, LichLamViecRequest lichLamViecRequest) {
        LichLamViec existingLichLamViec = lichLamViecRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Không tìm thấy lịch làm việc với ID: " + id));

        NhanVien nhanVien = nhanVienRepository.findById(lichLamViecRequest.getNhanVienId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + lichLamViecRequest.getNhanVienId()));
        CaLamViec caLamViec = caLamViecRepository.findById(lichLamViecRequest.getCaLamViecId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca làm việc với ID: " + lichLamViecRequest.getCaLamViecId()));

        // Kiểm tra ràng buộc duy nhất (nếu thay đổi nhân viên hoặc ngày)
        Optional<LichLamViec> existingScheduleForEmployee = lichLamViecRepository.findByNhanVienAndNgay(nhanVien, lichLamViecRequest.getNgay());
        if (existingScheduleForEmployee.isPresent() && !existingScheduleForEmployee.get().getId().equals(existingLichLamViec.getId())) {
            throw new RuntimeException("Nhân viên " + nhanVien.getTen() + " đã có lịch làm việc vào ngày " + lichLamViecRequest.getNgay() + ".");
        }

        existingLichLamViec.setNhanVien(nhanVien);
        existingLichLamViec.setCaLamViec(caLamViec);
        existingLichLamViec.setNgay(lichLamViecRequest.getNgay());
        // Trạng thái KHÔNG được cập nhật qua hàm này, chỉ qua updateTrangThaiLichLamViec
        // existingLichLamViec.setTrangThai(TrangThaiLichLamViec.valueOf(lichLamViecRequest.getTrangThai().toUpperCase()));
        existingLichLamViec.setGhiChu(lichLamViecRequest.getGhiChu());

        LichLamViec updatedLichLamViec = lichLamViecRepository.save(existingLichLamViec);
        return mapToResponse(updatedLichLamViec);
    }

    // --- PHƯƠNG THỨC NÀY ĐỂ QUẢN LÝ DUYỆT HOẶC TỪ CHỐI LỊCH LÀM VIỆC ---
    @Transactional
    public LichLamViecResponse approveOrRejectShift(Long id, String trangThai) {
        LichLamViec lichLamViec = lichLamViecRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch làm việc với ID: " + id));

        TrangThaiLichLamViec newStatus;
        try {
            newStatus = TrangThaiLichLamViec.valueOf(trangThai.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Trạng thái không hợp lệ: "+ trangThai + " Các trạng thái hợp lệ: " + List.of(TrangThaiLichLamViec.values()));
        }

        // Logic chuyển đổi trạng thái: chỉ quản lý mới có quyền này
        // Ví dụ: chỉ cho phép chuyển từ DANG_KY sang DUYET hoặc TU_CHOI
        if (lichLamViec.getTrangThaiLichLamViec() == TrangThaiLichLamViec.DANG_KY &&
                (newStatus == TrangThaiLichLamViec.DUYET || newStatus == TrangThaiLichLamViec.TU_CHOI)) {
            lichLamViec.setTrangThaiLichLamViec(newStatus);
        }
        // Có thể cho phép quản lý chuyển từ TU_CHOI về DANG_KY để nhân viên đăng ký lại
        else if (lichLamViec.getTrangThaiLichLamViec() == TrangThaiLichLamViec.TU_CHOI &&
                newStatus == TrangThaiLichLamViec.DANG_KY) {
            lichLamViec.setTrangThaiLichLamViec(newStatus);
        }
        else {
            throw new RuntimeException("Chuyển đổi trạng thái từ " + lichLamViec.getTrangThaiLichLamViec().name() + " sang " + newStatus.name() + " không hợp lệ.");
        }

        LichLamViec savedLichLamViec = lichLamViecRepository.save(lichLamViec);
        return mapToResponse(savedLichLamViec);
    }

    @Transactional
    public void deleteLichLamViec(Long id) {
        if (!lichLamViecRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy lịch làm việc với ID: " + id);
        }
        lichLamViecRepository.deleteById(id);
    }

    private LichLamViecResponse mapToResponse(LichLamViec lichLamViec) {
        LichLamViecResponse lichLamViecResponse = new LichLamViecResponse();
        lichLamViecResponse.setId(lichLamViec.getId());

        // Ánh xạ NhanVien (lưu ý: LichLamViec.nhanVien có thể null nếu bạn quay lại kịch bản "lịch trống")
        // Nhưng với nghiệp vụ mới, nhanVien không thể null
        NhanVienResponse nhanVienResponse = new NhanVienResponse();
        nhanVienResponse.setId(lichLamViec.getNhanVien().getId());
        nhanVienResponse.setTen(lichLamViec.getNhanVien().getTen());
        nhanVienResponse.setEmail(lichLamViec.getNhanVien().getEmail());
        nhanVienResponse.setSdt(lichLamViec.getNhanVien().getSdt());
        nhanVienResponse.setChucVu(lichLamViec.getNhanVien().getChucVu().name());
        nhanVienResponse.setNgayVaoLam(lichLamViec.getNhanVien().getNgayVaoLam());
        nhanVienResponse.setLuongCoBan(lichLamViec.getNhanVien().getLuongCoBan());
        lichLamViecResponse.setNhanVien(nhanVienResponse);

        // Ánh xạ CaLamViec sang CaLamViecResponse
        CaLamViecResponse caLamViecResponse = new CaLamViecResponse();
        caLamViecResponse.setId(lichLamViec.getCaLamViec().getId());
        caLamViecResponse.setTenCa(lichLamViec.getCaLamViec().getTenCa());
        caLamViecResponse.setGioBatDau(lichLamViec.getCaLamViec().getGioBatDau());
        caLamViecResponse.setGioKetThuc(lichLamViec.getCaLamViec().getGioKetThuc());
        lichLamViecResponse.setCaLamViec(caLamViecResponse);

        lichLamViecResponse.setNgay(lichLamViec.getNgay());
        lichLamViecResponse.setTrangThai(lichLamViec.getTrangThaiLichLamViec().name()); // Lấy tên trạng thái từ entity
        lichLamViecResponse.setGhiChu(lichLamViec.getGhiChu());
        return lichLamViecResponse;
    }
}