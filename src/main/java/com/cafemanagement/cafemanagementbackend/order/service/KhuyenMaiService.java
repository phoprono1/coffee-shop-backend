package com.cafemanagement.cafemanagementbackend.order.service;

import com.cafemanagement.cafemanagementbackend.order.dto.khuyen_mai.KhuyenMaiRequest;
import com.cafemanagement.cafemanagementbackend.order.dto.khuyen_mai.KhuyenMaiResponse;
import com.cafemanagement.cafemanagementbackend.order.entity.KhuyenMai;
import com.cafemanagement.cafemanagementbackend.order.repository.KhuyenMaiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class KhuyenMaiService {
    private final KhuyenMaiRepository khuyenMaiRepository;

    public KhuyenMaiService(KhuyenMaiRepository khuyenMaiRepository) {
        this.khuyenMaiRepository = khuyenMaiRepository;
    }

    @Transactional
    public KhuyenMaiResponse createKhuyenMai(KhuyenMaiRequest request) {
        // Kiểm tra trùng tên khuyến mãi
        if (khuyenMaiRepository.findByTenKhuyenMai(request.getTenKhuyenMai()).isPresent()) {
            throw new RuntimeException("Tên khuyến mãi đã tồn tại: " + request.getTenKhuyenMai());
        }

        // THÊM LOGIC KIỂM TRA NGÀY BẮT ĐẦU VÀO ĐÂY
        if (request.getNgayBatDau().isBefore(LocalDate.now())) {
            throw new RuntimeException("Ngày bắt đầu không được ở quá khứ.");
        }

        // Kiểm tra logic ngày tháng (Ngày kết thúc phải sau ngày bắt đầu)
        if (request.getNgayKetThuc().isBefore(request.getNgayBatDau())) {
            throw new RuntimeException("Ngày kết thúc không được trước ngày bắt đầu.");
        }

        // Kiểm tra chỉ có một trong hai loại giảm giá được cung cấp
        if (request.getPhanTramGiamGia() != null && request.getGiaTriGiamGiaCoDinh() != null) {
            throw new RuntimeException("Chỉ được cung cấp một trong hai: phần trăm giảm giá hoặc giá trị giảm giá cố định.");
        }
        if (request.getPhanTramGiamGia() == null && request.getGiaTriGiamGiaCoDinh() == null) {
            throw new RuntimeException("Phải cung cấp một trong hai: phần trăm giảm giá hoặc giá trị giảm giá cố định.");
        }

        KhuyenMai khuyenMai = new KhuyenMai();
        return saveOrUpdateKhuyenMai(request, khuyenMai);
    }

    public List<KhuyenMaiResponse> getAllKhuyenMai() {
        return khuyenMaiRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public KhuyenMaiResponse getKhuyenMaiById(Long id) {
        KhuyenMai khuyenMai = khuyenMaiRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi với ID: " + id));
        return mapToResponse(khuyenMai);
    }

    @Transactional
    public KhuyenMaiResponse updateKhuyenMai(Long id, KhuyenMaiRequest request) {
        KhuyenMai existingKhuyenMai = khuyenMaiRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi với ID: " + id));

        // Kiểm tra trùng tên khi cập nhật (trừ chính khuyến mãi đang cập nhật)
        Optional<KhuyenMai> khuyenMaiWithSameName = khuyenMaiRepository.findByTenKhuyenMai(request.getTenKhuyenMai());
        if (khuyenMaiWithSameName.isPresent() && !khuyenMaiWithSameName.get().getId().equals(id)) {
            throw new RuntimeException("Tên khuyến mãi đã tồn tại cho khuyến mãi khác: " + request.getTenKhuyenMai());
        }

        // Kiểm tra logic ngày tháng
        if (request.getNgayKetThuc().isBefore(request.getNgayBatDau())) {
            throw new RuntimeException("Ngày kết thúc không được trước ngày bắt đầu.");
        }

        // Kiểm tra chỉ có một trong hai loại giảm giá được cung cấp
        if (request.getPhanTramGiamGia() != null && request.getGiaTriGiamGiaCoDinh() != null) {
            throw new RuntimeException("Chỉ được cung cấp một trong hai: phần trăm giảm giá hoặc giá trị giảm giá cố định.");
        }
        if (request.getPhanTramGiamGia() == null && request.getGiaTriGiamGiaCoDinh() == null) {
            throw new RuntimeException("Phải cung cấp một trong hai: phần trăm giảm giá hoặc giá trị giảm giá cố định.");
        }

        return saveOrUpdateKhuyenMai(request, existingKhuyenMai);
    }

    // Phương thức chung để ánh xạ từ Request DTO sang Entity và lưu/cập nhật
    private KhuyenMaiResponse saveOrUpdateKhuyenMai(KhuyenMaiRequest request, KhuyenMai khuyenMaiToSave) {
        khuyenMaiToSave.setTenKhuyenMai(request.getTenKhuyenMai());
        khuyenMaiToSave.setMoTa(request.getMoTa());
        khuyenMaiToSave.setPhanTramGiamGia(request.getPhanTramGiamGia());
        khuyenMaiToSave.setGiaTriGiamGiaCoDinh(request.getGiaTriGiamGiaCoDinh());
        khuyenMaiToSave.setGiaTriToiThieuApDung(request.getGiaTriToiThieuApDung());
        khuyenMaiToSave.setNgayBatDau(request.getNgayBatDau());
        khuyenMaiToSave.setNgayKetThuc(request.getNgayKetThuc());
        khuyenMaiToSave.setTrangThaiKichHoat(request.getTrangThaiKichHoat());

        KhuyenMai savedKhuyenMai = khuyenMaiRepository.save(khuyenMaiToSave);
        return mapToResponse(savedKhuyenMai);
    }

    @Transactional
    public void deleteKhuyenMai(Long id) {
        if (!khuyenMaiRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy khuyến mãi với ID: " + id);
        }
        khuyenMaiRepository.deleteById(id);
    }

    // Map Entity to Response DTO
    private KhuyenMaiResponse mapToResponse(KhuyenMai khuyenMai) {
        KhuyenMaiResponse response = new KhuyenMaiResponse();
        response.setId(khuyenMai.getId());
        response.setTenKhuyenMai(khuyenMai.getTenKhuyenMai());
        response.setMoTa(khuyenMai.getMoTa());
        response.setPhanTramGiamGia(khuyenMai.getPhanTramGiamGia());
        response.setGiaTriGiamGiaCoDinh(khuyenMai.getGiaTriGiamGiaCoDinh());
        response.setGiaTriToiThieuApDung(khuyenMai.getGiaTriToiThieuApDung());
        response.setNgayBatDau(khuyenMai.getNgayBatDau());
        response.setNgayKetThuc(khuyenMai.getNgayKetThuc());
        boolean isEffectivelyActive = khuyenMai.isTrangThaiKichHoat() &&
                !khuyenMai.getNgayKetThuc().isBefore(LocalDate.now());
        response.setTrangThaiKichHoat(isEffectivelyActive); // Trả về trạng thái đã được tính toán
        return response;
    }

    // --- Phương thức để áp dụng khuyến mãi cho đơn hàng (sẽ dùng trong DonHangService) ---
    public Optional<KhuyenMai> getActiveKhuyenMaiById(Long khuyenMaiId) {
        LocalDate today = LocalDate.now();
        Optional<KhuyenMai> khuyenMaiOptional = khuyenMaiRepository.findById(khuyenMaiId);

        if (khuyenMaiOptional.isPresent()) {
            KhuyenMai km = khuyenMaiOptional.get();
            // Kiểm tra trạng thái kích hoạt và thời gian hợp lệ
            // Gọi phương thức từ Repository
            // Cách gọi này đúng với logic nhưng lỗi nằm ở định nghĩa Repository.
            // Nếu bạn muốn dùng phương thức Repository, bạn sẽ gọi như sau:
            // List<KhuyenMai> activePromotions = khuyenMaiRepository.findByNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqualAndTrangThaiKichHoatTrue(today, today);
            // Sau đó lọc lấy khuyến mãi có ID đó từ list.

            // Cách hiện tại của bạn trong getActiveKhuyenMaiById đã đúng logic tự kiểm tra ngày tháng:
            if (km.isTrangThaiKichHoat() &&
                    !today.isBefore(km.getNgayBatDau()) && // Ngày hiện tại >= Ngày bắt đầu
                    !today.isAfter(km.getNgayKetThuc())) {  // Ngày hiện tại <= Ngày kết thúc
                return Optional.of(km);
            }
        }
        return Optional.empty();
    }

    // Tùy chọn: Nếu bạn cần một phương thức để lấy TẤT CẢ các khuyến mãi đang hoạt động
    public List<KhuyenMaiResponse> getCurrentlyActiveKhuyenMais() {
        LocalDate today = LocalDate.now();
        List<KhuyenMai> activeKhuyenMais = khuyenMaiRepository.findByNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqualAndTrangThaiKichHoatTrue(today, today);
        return activeKhuyenMais.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
}