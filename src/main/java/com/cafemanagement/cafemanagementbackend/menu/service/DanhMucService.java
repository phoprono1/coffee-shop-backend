package com.cafemanagement.cafemanagementbackend.menu.service;

import com.cafemanagement.cafemanagementbackend.menu.dto.danh_muc.DanhMucRequest;
import com.cafemanagement.cafemanagementbackend.menu.dto.danh_muc.DanhMucResponse;
import com.cafemanagement.cafemanagementbackend.menu.entity.DanhMuc;
import com.cafemanagement.cafemanagementbackend.menu.repository.DanhMucRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DanhMucService {
    private final DanhMucRepository danhMucRepository;

    public DanhMucService(DanhMucRepository danhMucRepository) {
        this.danhMucRepository = danhMucRepository;
    }

    @Transactional
    public DanhMucResponse createDanhMuc(DanhMucRequest request) {
        // Kiểm tra trùng tên danh mục
        if (danhMucRepository.findByTenDanhMuc(request.getTenDanhMuc()).isPresent()) {
            throw new RuntimeException("Tên danh mục đã tồn tại: " + request.getTenDanhMuc());
        }

        DanhMuc danhMuc = new DanhMuc();
        mapRequestToEntity(request, danhMuc);

        DanhMuc savedDanhMuc = danhMucRepository.save(danhMuc);
        return mapToResponse(savedDanhMuc);
    }

    public List<DanhMucResponse> getAllDanhMuc() {
        return danhMucRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public DanhMucResponse getDanhMucById(Long id) {
        DanhMuc danhMuc = danhMucRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));
        return mapToResponse(danhMuc);
    }

    @Transactional
    public DanhMucResponse updateDanhMuc(Long id, DanhMucRequest request) {
        DanhMuc existingDanhMuc = danhMucRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));

        // Kiểm tra trùng tên khi cập nhật (trừ chính danh mục đang cập nhật)
        Optional<DanhMuc> danhMucWithSameName = danhMucRepository.findByTenDanhMuc(request.getTenDanhMuc());
        if (danhMucWithSameName.isPresent() && !danhMucWithSameName.get().getId().equals(id)) {
            throw new RuntimeException("Tên danh mục đã tồn tại cho danh mục khác: " + request.getTenDanhMuc());
        }

        mapRequestToEntity(request, existingDanhMuc);

        DanhMuc updatedDanhMuc = danhMucRepository.save(existingDanhMuc);
        return mapToResponse(updatedDanhMuc);
    }

    @Transactional
    public void deleteDanhMuc(Long id) {
        if (!danhMucRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy danh mục với ID: " + id);
        }
        // TODO: Cần thêm logic kiểm tra xem có ThucDon nào đang liên kết với danh mục này không.
        // Nếu có, không cho xóa hoặc yêu cầu chuyển các món đó sang danh mục khác trước khi xóa.
        // Đây là một ràng buộc nghiệp vụ quan trọng.
        danhMucRepository.deleteById(id);
    }

    // Helper method để ánh xạ Request DTO sang Entity
    private void mapRequestToEntity(DanhMucRequest request, DanhMuc entity) {
        entity.setTenDanhMuc(request.getTenDanhMuc());
        entity.setMoTa(request.getMoTa());
    }

    // Helper method để ánh xạ Entity sang Response DTO
    private DanhMucResponse mapToResponse(DanhMuc danhMuc) {
        DanhMucResponse response = new DanhMucResponse();
        response.setId(danhMuc.getId());
        response.setTenDanhMuc(danhMuc.getTenDanhMuc());
        response.setMoTa(danhMuc.getMoTa());
        return response;
    }
}