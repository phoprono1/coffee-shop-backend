package com.cafemanagement.cafemanagementbackend.menu.service;

import com.cafemanagement.cafemanagementbackend.menu.dto.danh_muc.DanhMucResponse; // Import DanhMucResponse
import com.cafemanagement.cafemanagementbackend.menu.dto.thuc_don.ThucDonRequest;
import com.cafemanagement.cafemanagementbackend.menu.dto.thuc_don.ThucDonResponse;
import com.cafemanagement.cafemanagementbackend.menu.entity.DanhMuc; // Import DanhMuc entity
import com.cafemanagement.cafemanagementbackend.menu.entity.ThucDon;
// import com.cafemanagement.cafemanagementbackend.menu.enums.LoaiMon; // <-- XÓA DÒNG NÀY
import com.cafemanagement.cafemanagementbackend.menu.repository.DanhMucRepository; // <-- THÊM DÒNG NÀY
import com.cafemanagement.cafemanagementbackend.menu.repository.ThucDonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ThucDonService {
    private final ThucDonRepository thucDonRepository;
    private final DanhMucRepository danhMucRepository; // <-- THÊM DÒNG NÀY

    public ThucDonService(ThucDonRepository thucDonRepository, DanhMucRepository danhMucRepository) { // <-- Cập nhật constructor
        this.thucDonRepository = thucDonRepository;
        this.danhMucRepository = danhMucRepository;
    }

    @Transactional
    public ThucDonResponse createThucDon(ThucDonRequest thucDonRequest) {
        if (thucDonRepository.findByTenMon(thucDonRequest.getTenMon()).isPresent()) {
            throw new RuntimeException("Món này đã tồn tại: " +  thucDonRequest.getTenMon());
        }

        ThucDon thucDon = new ThucDon();
        return saveOrUpdateThucDon(thucDonRequest, thucDon);
    }

    public List<ThucDonResponse> getAllThucDon() {
        return thucDonRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public ThucDonResponse getThucDonById(Long id) {
        ThucDon thucDon = thucDonRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy thực đơn với ID: " + id));
        return mapToResponse(thucDon);
    }

    @Transactional
    public ThucDonResponse updateThucDon(Long id, ThucDonRequest thucDonRequest) {
        ThucDon existingThucDon = thucDonRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy thực đơn với ID: " + id));

        // Kiểm tra trùng tên khi cập nhật (trừ chính món đang cập nhật)
        Optional<ThucDon> thucDonWithSameName = thucDonRepository.findByTenMon(thucDonRequest.getTenMon());
        if (thucDonWithSameName.isPresent() && !thucDonWithSameName.get().getId().equals(id)) {
            throw new RuntimeException("Tên món đã tồn tại cho món khác: " + thucDonRequest.getTenMon());
        }

        return saveOrUpdateThucDon(thucDonRequest, existingThucDon);
    }

    // Đổi tên phương thức để phản ánh rõ hơn chức năng tạo/cập nhật
    private ThucDonResponse saveOrUpdateThucDon(ThucDonRequest thucDonRequest, ThucDon thucDonToSave) {
        // Lấy đối tượng DanhMuc từ DB bằng ID
        DanhMuc danhMuc = danhMucRepository.findById(thucDonRequest.getDanhMucId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + thucDonRequest.getDanhMucId()));

        thucDonToSave.setTenMon(thucDonRequest.getTenMon());
        thucDonToSave.setMoTa(thucDonRequest.getMoTa());
        thucDonToSave.setGia(thucDonRequest.getGia());
        thucDonToSave.setDanhMuc(danhMuc); // <-- GÁN ĐỐI TƯỢNG DANH MỤC
        thucDonToSave.setUrlHinhAnh(thucDonRequest.getUrlHinhAnh());
        thucDonToSave.setKhaDung(thucDonRequest.getKhaDung()); // Dùng .getKhaDung() cho Boolean Wrapper trong DTO

        ThucDon updatedThucDon = thucDonRepository.save(thucDonToSave);

        return mapToResponse(updatedThucDon);
    }

    @Transactional
    public void deleteThucDon(Long id) {
        if (!thucDonRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy món với ID: " + id);
        }
        // TODO: Cần thêm logic kiểm tra xem món này có còn trong ChiTietDonHang hoặc CongThuc nào không.
        // Nếu có, không cho xóa hoặc cảnh báo.
        thucDonRepository.deleteById(id);
    }

    // Map Entity to Response DTO
    private ThucDonResponse mapToResponse(ThucDon thucDon) {
        ThucDonResponse thucDonResponse = new ThucDonResponse();
        thucDonResponse.setId(thucDon.getId());
        thucDonResponse.setTenMon(thucDon.getTenMon());
        thucDonResponse.setMoTa(thucDon.getMoTa());
        thucDonResponse.setGia(thucDon.getGia());

        // Ánh xạ DanhMuc sang DanhMucResponse
        DanhMucResponse danhMucResponse = new DanhMucResponse();
        danhMucResponse.setId(thucDon.getDanhMuc().getId());
        danhMucResponse.setTenDanhMuc(thucDon.getDanhMuc().getTenDanhMuc());
        danhMucResponse.setMoTa(thucDon.getDanhMuc().getMoTa());
        thucDonResponse.setDanhMuc(danhMucResponse); // <-- GÁN DANH MỤC RESPONSE

        thucDonResponse.setUrlHinhAnh(thucDon.getUrlHinhAnh());
        thucDonResponse.setKhaDung(thucDon.isKhaDung());
        return thucDonResponse;
    }
}