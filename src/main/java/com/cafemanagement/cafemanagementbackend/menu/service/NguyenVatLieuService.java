package com.cafemanagement.cafemanagementbackend.menu.service;

import com.cafemanagement.cafemanagementbackend.inventory.entity.ChiTietPhieuNhapKho;
import com.cafemanagement.cafemanagementbackend.inventory.repository.ChiTietPhieuNhapKhoRepository;
import com.cafemanagement.cafemanagementbackend.menu.dto.nguyen_vat_lieu.NguyenVatLieuRequest;
import com.cafemanagement.cafemanagementbackend.menu.dto.nguyen_vat_lieu.NguyenVatLieuResponse;
import com.cafemanagement.cafemanagementbackend.menu.entity.NguyenVatLieu;
import com.cafemanagement.cafemanagementbackend.menu.enums.DonViTinh;
import com.cafemanagement.cafemanagementbackend.menu.repository.NguyenVatLieuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NguyenVatLieuService {
    private final NguyenVatLieuRepository nguyenVatLieuRepository;
    private final ChiTietPhieuNhapKhoRepository chiTietPhieuNhapKhoRepository;

    public NguyenVatLieuService(NguyenVatLieuRepository nguyenVatLieuRepository,
                                ChiTietPhieuNhapKhoRepository chiTietPhieuNhapKhoRepository) {
        this.nguyenVatLieuRepository = nguyenVatLieuRepository;
        this.chiTietPhieuNhapKhoRepository = chiTietPhieuNhapKhoRepository;
    }

    @Transactional
    public NguyenVatLieuResponse createNguyenVatLieu(NguyenVatLieuRequest nguyenVatLieuRequest) {
        if (nguyenVatLieuRepository.findByTenNguyenLieu(nguyenVatLieuRequest.getTenNguyenLieu()).isPresent()) {
            throw new RuntimeException("Nguyên liệu này đã tồn tại: " + nguyenVatLieuRequest.getTenNguyenLieu());
        }

        NguyenVatLieu nguyenVatLieu = new NguyenVatLieu();
        nguyenVatLieu.setTenNguyenLieu(nguyenVatLieuRequest.getTenNguyenLieu());
        try {
            nguyenVatLieu.setDonViTinh(DonViTinh.valueOf(nguyenVatLieuRequest.getDonViTinh().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Đơn vị tính không hợp lệ: " + nguyenVatLieuRequest.getDonViTinh() + ". Các đơn vị tính hợp lệ: " + List.of(DonViTinh.values()));
        }
        nguyenVatLieu.setSoLuongTonHienTai(nguyenVatLieuRequest.getSoLuongTonHienTai());
        nguyenVatLieu.setMucCanhBaoTonKho(nguyenVatLieuRequest.getMucCanhBaoTonKho());

        NguyenVatLieu savedNguyenVatLieu = nguyenVatLieuRepository.save(nguyenVatLieu);
        return mapToResponse(savedNguyenVatLieu);
    }

    public List<NguyenVatLieuResponse> getAllNguyenVatLieu() {
        return nguyenVatLieuRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public NguyenVatLieuResponse getNguyenVatLieuById(Long id) {
        NguyenVatLieu nguyenVatLieu = nguyenVatLieuRepository.findById(id).orElseThrow(()-> new RuntimeException("Không tìm thấy nguyên vật liệu với ID: " + id));
        return mapToResponse(nguyenVatLieu);
    }

    @Transactional
    public NguyenVatLieuResponse updateNguyenVatLieu(Long id, NguyenVatLieuRequest nguyenVatLieuRequest) {
        NguyenVatLieu existingNguyenVatLieu = nguyenVatLieuRepository.findById(id).orElseThrow(()-> new RuntimeException("Không tìm thấy nguyên vật liệu với ID: " + id));
        existingNguyenVatLieu.setTenNguyenLieu(nguyenVatLieuRequest.getTenNguyenLieu());
        try {
            existingNguyenVatLieu.setDonViTinh(DonViTinh.valueOf(nguyenVatLieuRequest.getDonViTinh().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Đơn vị tính không hợp lệ: " + nguyenVatLieuRequest.getDonViTinh() + ". Các đơn vị tính hợp lệ: " + List.of(DonViTinh.values()));
        }
        existingNguyenVatLieu.setSoLuongTonHienTai(nguyenVatLieuRequest.getSoLuongTonHienTai());
        existingNguyenVatLieu.setMucCanhBaoTonKho(nguyenVatLieuRequest.getMucCanhBaoTonKho());

        NguyenVatLieu updatedNguyenVatLieu = nguyenVatLieuRepository.save(existingNguyenVatLieu);
        return mapToResponse(updatedNguyenVatLieu);
    }

    @Transactional
    public void deleteNguyenVatLieu(Long id) {
        if (!nguyenVatLieuRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy nguyên vật liệu với ID: " + id);
        }
        nguyenVatLieuRepository.deleteById(id);
    }

    @Transactional(readOnly = true) // Đây là thao tác chỉ đọc, nên dùng readOnly = true
    public BigDecimal getAverageCost(Long nguyenVatLieuId) {
        NguyenVatLieu nguyenVatLieu = nguyenVatLieuRepository.findById(nguyenVatLieuId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nguyên vật liệu với ID: " + nguyenVatLieuId));

        // Lấy tất cả các chi tiết phiếu nhập kho của nguyên vật liệu này
        List<ChiTietPhieuNhapKho> importDetails = chiTietPhieuNhapKhoRepository.findByNguyenVatLieuId(nguyenVatLieuId);

        if (importDetails.isEmpty()) {
            return BigDecimal.ZERO; // Nếu chưa bao giờ nhập, giá vốn là 0
        }

        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal totalQuantity = BigDecimal.ZERO;

        for (ChiTietPhieuNhapKho detail : importDetails) {
            totalCost = totalCost.add(detail.getSoLuongNhap().multiply(detail.getDonGiaNhap()));
            totalQuantity = totalQuantity.add(detail.getSoLuongNhap());
        }

        if (totalQuantity.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO; // Tránh chia cho 0 nếu tổng số lượng nhập là 0
        }

        // Tính giá vốn trung bình: Tổng chi phí / Tổng số lượng
        return totalCost.divide(totalQuantity, 2, RoundingMode.HALF_UP); // Làm tròn 2 chữ số thập phân
    }

    private NguyenVatLieuResponse mapToResponse(NguyenVatLieu nguyenVatLieu) {
        NguyenVatLieuResponse nguyenVatLieuResponse = new NguyenVatLieuResponse();
        nguyenVatLieuResponse.setId(nguyenVatLieu.getId());
        nguyenVatLieuResponse.setTenNguyenLieu(nguyenVatLieu.getTenNguyenLieu());
        nguyenVatLieuResponse.setDonViTinh(nguyenVatLieu.getDonViTinh().name());
        nguyenVatLieuResponse.setSoLuongTonHienTai(nguyenVatLieu.getSoLuongTonHienTai());
        nguyenVatLieuResponse.setMucCanhBaoTonKho(nguyenVatLieu.getMucCanhBaoTonKho());
        return nguyenVatLieuResponse;
    }
}
