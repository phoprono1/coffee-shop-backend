package com.cafemanagement.cafemanagementbackend.employee.service;

import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienRequest;
import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienResponse;
import com.cafemanagement.cafemanagementbackend.employee.enums.ChucVu;
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NhanVienService {
    private final NhanVienRepository nhanVienRepository;
    private final PasswordEncoder passwordEncoder;

    public NhanVienService(NhanVienRepository nhanVienRepository, PasswordEncoder passwordEncoder) {
        this.nhanVienRepository = nhanVienRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String encodePassword(String plainPassword) {
        return passwordEncoder.encode(plainPassword);
    }

    public boolean matchesPassword(String plainPassword, String encodedPassword) {
        return passwordEncoder.matches(plainPassword, encodedPassword);
    }

    @Transactional
    public NhanVienResponse createNhanVien(NhanVienRequest nhanVienRequest) {
        if (nhanVienRepository.findByEmail(nhanVienRequest.getEmail()).isPresent()) {
            throw new RuntimeException("Email đã tồn tại: " + nhanVienRequest.getEmail());
        }

        if (nhanVienRequest.getMatKhau() == null || nhanVienRequest.getMatKhau().isBlank()) {
            throw new IllegalArgumentException("Mật khẩu là bắt buộc khi tạo nhân viên mới.");
        }

        String encodedPassword = encodePassword(nhanVienRequest.getMatKhau());
        NhanVien nhanVien = new NhanVien();
        setThongTinNhanVien(nhanVienRequest, nhanVien);
        nhanVien.setMatKhau(encodedPassword);

        NhanVien savedNhanVien = nhanVienRepository.save(nhanVien);
        return mapToResponse(savedNhanVien);
    }

    private void setThongTinNhanVien(NhanVienRequest nhanVienRequest, NhanVien nhanVien) {
        nhanVien.setTen(nhanVienRequest.getTen());
        nhanVien.setEmail(nhanVienRequest.getEmail());
        nhanVien.setSdt(nhanVienRequest.getSdt());
        try {
            nhanVien.setChucVu(ChucVu.valueOf(nhanVienRequest.getChucVu().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Chức vụ không hợp lệ: " + nhanVienRequest.getChucVu() + ". Các chức vụ hợp lệ: " + List.of(ChucVu.values()));
        }
        nhanVien.setNgayVaoLam(nhanVienRequest.getNgayVaoLam());
        nhanVien.setLuongCoBan(nhanVienRequest.getLuongCoBan());
    }

    public List<NhanVienResponse> getAllNhanVien() {
        return nhanVienRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public NhanVienResponse getNhanVienById(Long id) {
        NhanVien nhanVien = nhanVienRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + id));
        return mapToResponse(nhanVien);
    }

    @Transactional
    public NhanVienResponse updateNhanVien(Long id, NhanVienRequest nhanVienRequest) {
        NhanVien existingNhanVien = nhanVienRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + id));

        // 1. Cập nhật các thông tin chung
        setThongTinNhanVien(nhanVienRequest, existingNhanVien);

        // 2. THÊM LOGIC CẬP NHẬT MẬT KHẨU CÓ ĐIỀU KIỆN
        String newPassword = nhanVienRequest.getMatKhau();
        if (newPassword != null && !newPassword.isBlank()) {
            // Chỉ mã hóa và cập nhật nếu người dùng cung cấp mật khẩu mới
            existingNhanVien.setMatKhau(passwordEncoder.encode(newPassword));
        }
        // Nếu newPassword là null hoặc rỗng, chúng ta không làm gì cả, giữ nguyên mật khẩu cũ.

        NhanVien updatedNhanVien = nhanVienRepository.save(existingNhanVien);
        return mapToResponse(updatedNhanVien);
    }

    @Transactional
    public void deleteNhanVien(long id) {
        if (!nhanVienRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy nhân viên với ID: " + id);
        }

        nhanVienRepository.deleteById(id);
    }

    private NhanVienResponse mapToResponse(NhanVien nhanVien) {
        NhanVienResponse nhanVienResponse = new NhanVienResponse();
        nhanVienResponse.setId(nhanVien.getId());
        nhanVienResponse.setTen(nhanVien.getTen());
        nhanVienResponse.setEmail(nhanVien.getEmail());
        nhanVienResponse.setSdt(nhanVien.getSdt());
        nhanVienResponse.setChucVu(nhanVien.getChucVu().name());
        nhanVienResponse.setNgayVaoLam(nhanVien.getNgayVaoLam());
        nhanVienResponse.setLuongCoBan(nhanVien.getLuongCoBan());
        return nhanVienResponse;
    }
}
