package com.cafemanagement.cafemanagementbackend.table.service;

import com.cafemanagement.cafemanagementbackend.table.dto.ban.BanRequest;
import com.cafemanagement.cafemanagementbackend.table.dto.ban.BanResponse;
import com.cafemanagement.cafemanagementbackend.table.entity.Ban;
import com.cafemanagement.cafemanagementbackend.table.enums.TrangThaiBan;
import com.cafemanagement.cafemanagementbackend.table.enums.ViTri;
import com.cafemanagement.cafemanagementbackend.table.repository.BanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BanService {
    private final BanRepository banRepository;

    public BanService(BanRepository banRepository) {
        this.banRepository = banRepository;
    }

    @Transactional
    public BanResponse createBan(BanRequest banRequest) {
        // Kiểm tra xem vị trí có hợp lệ không
        ViTri viTriEnum;
        try {
            viTriEnum = ViTri.valueOf(banRequest.getViTri().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Vị trí không hợp lệ: " + banRequest.getViTri() + ". Các vị trí hợp lệ: " + List.of(ViTri.values()));
        }

        Ban ban = new Ban();
        ban.setViTri(viTriEnum);
        ban.setSucChua(banRequest.getSucChua());
        ban.setTrangThaiBan(TrangThaiBan.TRONG); // Mặc định trạng thái ban đầu là TRONG

        // --- Mấu chốt: Lưu Ban lần đầu để có ID, sau đó cập nhật soBan ---
        ban = banRepository.save(ban); // Lưu lần 1 để Hibernate gán ID

        // Tạo soBan dựa trên ID đã được gán
        String generatedSoBan = "Bàn " + ban.getId();
        ban.setSoBan(generatedSoBan); // Gán soBan đã tạo

        // Lưu Ban lần 2 để cập nhật soBan vào DB
        Ban savedBan = banRepository.save(ban);

        return mapToResponse(savedBan);
    }

    public List<BanResponse> getAllBan() {
        return banRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public BanResponse getBanById(Long id) {
        Ban ban = banRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy bàn với ID: " + id));
        return mapToResponse(ban);
    }

    @Transactional
    public BanResponse updateBan(Long id, BanRequest banRequest) {
        Ban existingBan = banRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy bàn với ID: " + id));

        ViTri viTriEnum;
        try {
            viTriEnum = ViTri.valueOf(banRequest.getViTri().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Vị trí không hợp lệ: " + banRequest.getViTri() + ". Các vị trí hợp lệ: " + List.of(ViTri.values()));
        }

        existingBan.setViTri(viTriEnum);
        existingBan.setSucChua(banRequest.getSucChua());
        // Không cập nhật soBan từ request, vì nó được tự động tạo hoặc chỉ có quản lý/system mới đổi
        // Tùy chọn: nếu muốn cho phép update soBan thủ công, thêm trường soBan vào request và xử lý ở đây.

        Ban updatedBan = banRepository.save(existingBan);
        return mapToResponse(updatedBan);
    }

    @Transactional
    public BanResponse updateTrangThaiBan(Long id, String trangThai) {
        Ban ban = banRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bàn với ID: " + id));

        TrangThaiBan newStatus;
        try {
            newStatus = TrangThaiBan.valueOf(trangThai.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Trạng thái không hợp lệ: " + trangThai + ". Các trạng thái hợp lệ: " + List.of(TrangThaiBan.values()));
        }

        // Logic kiểm tra chuyển đổi trạng thái (nếu có)
        // Ví dụ: Không thể chuyển từ CO_KHACH sang TRONG nếu chưa CAN_DON
        ban.setTrangThaiBan(newStatus);
        Ban savedBan = banRepository.save(ban);
        return mapToResponse(savedBan);
    }

    @Transactional
    public void deleteBan(Long id) {
        if (!banRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy bàn với ID: " + id);
        }
        banRepository.deleteById(id);
    }

    private BanResponse mapToResponse(Ban ban) {
        BanResponse response = new BanResponse();
        response.setId(ban.getId());
        response.setSoBan(ban.getSoBan());
        response.setViTri(ban.getViTri().name());
        response.setSucChua(ban.getSucChua());
        response.setTrangThaiBan(ban.getTrangThaiBan().name());
        return response;
    }
}