package com.cafemanagement.cafemanagementbackend.inventory.service;

import com.cafemanagement.cafemanagementbackend.inventory.dto.nha_cung_cap.NhaCungCapRequest;
import com.cafemanagement.cafemanagementbackend.inventory.dto.nha_cung_cap.NhaCungCapResponse;
import com.cafemanagement.cafemanagementbackend.inventory.entity.NhaCungCap;
import com.cafemanagement.cafemanagementbackend.inventory.repository.NhaCungCapRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NhaCungCapService {
    private final NhaCungCapRepository nhaCungCapRepository;

    public NhaCungCapService(NhaCungCapRepository nhaCungCapRepository) {
        this.nhaCungCapRepository = nhaCungCapRepository;
    }

    @Transactional
    public NhaCungCapResponse createNhaCungCap(NhaCungCapRequest request) {
        // Kiểm tra trùng lặp theo tên, email, sdt
        if (nhaCungCapRepository.findByTenNhaCungCap(request.getTenNhaCungCap()).isPresent()) {
            throw new RuntimeException("Tên nhà cung cấp đã tồn tại: " + request.getTenNhaCungCap());
        }
        if (nhaCungCapRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email nhà cung cấp đã tồn tại: " + request.getEmail());
        }
        if (nhaCungCapRepository.findBySoDienThoai(request.getSoDienThoai()).isPresent()) {
            throw new RuntimeException("Số điện thoại nhà cung cấp đã tồn tại: " + request.getSoDienThoai());
        }

        NhaCungCap nhaCungCap = new NhaCungCap();
        mapRequestToEntity(request, nhaCungCap);

        NhaCungCap savedNhaCungCap = nhaCungCapRepository.save(nhaCungCap);
        return mapToResponse(savedNhaCungCap);
    }

    public List<NhaCungCapResponse> getAllNhaCungCap() {
        return nhaCungCapRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public NhaCungCapResponse getNhaCungCapById(Long id) {
        NhaCungCap nhaCungCap = nhaCungCapRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà cung cấp với ID: " + id));
        return mapToResponse(nhaCungCap);
    }

    @Transactional
    public NhaCungCapResponse updateNhaCungCap(Long id, NhaCungCapRequest request) {
        NhaCungCap existingNhaCungCap = nhaCungCapRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà cung cấp với ID: " + id));

        // Kiểm tra trùng lặp cho các trường unique (trừ chính entity đang cập nhật)
        Optional<NhaCungCap> byName = nhaCungCapRepository.findByTenNhaCungCap(request.getTenNhaCungCap());
        if (byName.isPresent() && !byName.get().getId().equals(id)) {
            throw new RuntimeException("Tên nhà cung cấp đã tồn tại cho nhà cung cấp khác: " + request.getTenNhaCungCap());
        }
        Optional<NhaCungCap> byEmail = nhaCungCapRepository.findByEmail(request.getEmail());
        if (byEmail.isPresent() && !byEmail.get().getId().equals(id)) {
            throw new RuntimeException("Email nhà cung cấp đã tồn tại cho nhà cung cấp khác: " + request.getEmail());
        }
        Optional<NhaCungCap> byPhone = nhaCungCapRepository.findBySoDienThoai(request.getSoDienThoai());
        if (byPhone.isPresent() && !byPhone.get().getId().equals(id)) {
            throw new RuntimeException("Số điện thoại nhà cung cấp đã tồn tại cho nhà cung cấp khác: " + request.getSoDienThoai());
        }

        mapRequestToEntity(request, existingNhaCungCap);

        NhaCungCap updatedNhaCungCap = nhaCungCapRepository.save(existingNhaCungCap);
        return mapToResponse(updatedNhaCungCap);
    }

    @Transactional
    public void deleteNhaCungCap(Long id) {
        if (!nhaCungCapRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy nhà cung cấp với ID: " + id);
        }
        // Có thể thêm logic kiểm tra xem nhà cung cấp này có còn phiếu nhập kho nào không
        // Nếu có, có thể không cho xóa hoặc cảnh báo
        nhaCungCapRepository.deleteById(id);
    }

    // Helper method để ánh xạ Request DTO sang Entity
    private void mapRequestToEntity(NhaCungCapRequest request, NhaCungCap entity) {
        entity.setTenNhaCungCap(request.getTenNhaCungCap());
        entity.setDiaChi(request.getDiaChi());
        entity.setSoDienThoai(request.getSoDienThoai());
        entity.setEmail(request.getEmail());
    }

    // Helper method để ánh xạ Entity sang Response DTO
    private NhaCungCapResponse mapToResponse(NhaCungCap nhaCungCap) {
        NhaCungCapResponse response = new NhaCungCapResponse();
        response.setId(nhaCungCap.getId());
        response.setTenNhaCungCap(nhaCungCap.getTenNhaCungCap());
        response.setDiaChi(nhaCungCap.getDiaChi());
        response.setSoDienThoai(nhaCungCap.getSoDienThoai());
        response.setEmail(nhaCungCap.getEmail());
        return response;
    }
}