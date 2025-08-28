package com.cafemanagement.cafemanagementbackend.menu.service;

import com.cafemanagement.cafemanagementbackend.menu.dto.cong_thuc.CongThucRequest;
import com.cafemanagement.cafemanagementbackend.menu.dto.cong_thuc.CongThucResponse;
import com.cafemanagement.cafemanagementbackend.menu.dto.danh_muc.DanhMucResponse; // <-- THÊM DÒNG NÀY
import com.cafemanagement.cafemanagementbackend.menu.dto.nguyen_vat_lieu.NguyenVatLieuResponse;
import com.cafemanagement.cafemanagementbackend.menu.dto.thuc_don.ThucDonResponse;
import com.cafemanagement.cafemanagementbackend.menu.entity.CongThuc;
import com.cafemanagement.cafemanagementbackend.menu.entity.NguyenVatLieu;
import com.cafemanagement.cafemanagementbackend.menu.entity.ThucDon;
import com.cafemanagement.cafemanagementbackend.menu.repository.CongThucRepository;
import com.cafemanagement.cafemanagementbackend.menu.repository.NguyenVatLieuRepository;
import com.cafemanagement.cafemanagementbackend.menu.repository.ThucDonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CongThucService {
    private final CongThucRepository congThucRepository;
    private final ThucDonRepository thucDonRepository;
    private final NguyenVatLieuRepository nguyenVatLieuRepository;
    // Không cần tiêm DanhMucRepository ở đây vì ThucDonService đã xử lý việc tìm DanhMuc.
    // CongThucService chỉ cần ánh xạ từ ThucDon.getDanhMuc()

    public CongThucService(CongThucRepository congThucRepository, ThucDonRepository thucDonRepository, NguyenVatLieuRepository nguyenVatLieuRepository) {
        this.congThucRepository = congThucRepository;
        this.thucDonRepository = thucDonRepository;
        this.nguyenVatLieuRepository = nguyenVatLieuRepository;
    }

    @Transactional
    public CongThucResponse createCongThuc(CongThucRequest congThucRequest) {
        CongThuc congThuc = new CongThuc();

        ThucDon thucDon = thucDonRepository.findById(congThucRequest.getThucDonId())
                .orElseThrow(()->new RuntimeException("Không tìm thấy thực đơn với ID: " +  congThucRequest.getThucDonId()));

        NguyenVatLieu nguyenVatLieu = nguyenVatLieuRepository.findById(congThucRequest.getNguyenVatLieuId())
                .orElseThrow(()->new RuntimeException("Không tìm thấy nguyên vật liệu với ID: " + congThucRequest.getNguyenVatLieuId()));

        Optional<CongThuc> existingCongThuc = congThucRepository.findByThucDonAndNguyenVatLieu(thucDon, nguyenVatLieu);
        if (existingCongThuc.isPresent()) {
            throw new RuntimeException("Món ăn " + thucDon.getTenMon() + " với nguyên vật liệu " + nguyenVatLieu.getTenNguyenLieu() + " đã tồn tại công thức.");
        }

        congThuc.setThucDon(thucDon);
        congThuc.setNguyenVatLieu(nguyenVatLieu);
        congThuc.setSoLuongSuDung(congThucRequest.getSoLuongSuDung());

        CongThuc savedCongThuc = congThucRepository.save(congThuc);

        return mapToResponse(savedCongThuc);
    }

    public List<CongThucResponse> getAllCongThuc() {
        return congThucRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public CongThucResponse getCongThucById(Long id) {
        CongThuc congThuc = congThucRepository.findById(id).orElseThrow(()->new RuntimeException("Không tìm thấy công thức với ID: " + id));
        return mapToResponse(congThuc);
    }

    @Transactional
    public CongThucResponse updateCongThuc(Long id, CongThucRequest congThucRequest) {
        CongThuc existingCongThuc = congThucRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Không tìm thấy công thức với ID: " + id));

        ThucDon thucDon = thucDonRepository.findById(congThucRequest.getThucDonId())
                .orElseThrow(()->new RuntimeException("Không tìm thấy thực đơn với ID: " +  congThucRequest.getThucDonId()));

        NguyenVatLieu nguyenVatLieu = nguyenVatLieuRepository.findById(congThucRequest.getNguyenVatLieuId())
                .orElseThrow(()->new RuntimeException("Không tìm thấy nguyên vật liệu với ID: " + congThucRequest.getNguyenVatLieuId()));

        existingCongThuc.setThucDon(thucDon);
        existingCongThuc.setNguyenVatLieu(nguyenVatLieu);
        existingCongThuc.setSoLuongSuDung(congThucRequest.getSoLuongSuDung());

        CongThuc updatedCongThuc = congThucRepository.save(existingCongThuc);
        return mapToResponse(updatedCongThuc);
    }

    public void deleteCongThuc(Long id) {
        if (!congThucRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy công thưc với ID: " + id);
        }
        // TODO: Cần thêm logic kiểm tra xem công thức này có còn đang được sử dụng hay có ràng buộc nào không.
        // Ví dụ: có cần hoàn tác tồn kho nếu đã trừ dựa trên công thức này không (thường không, trừ khi có nghiệp vụ phức tạp)
        congThucRepository.deleteById(id);
    }


    private CongThucResponse mapToResponse(CongThuc congThuc) {
        CongThucResponse congThucResponse = new CongThucResponse();
        congThucResponse.setId(congThuc.getId());

        // Thực đơn
        ThucDonResponse thucDonResponse = new ThucDonResponse();
        thucDonResponse.setId(congThuc.getThucDon().getId());
        thucDonResponse.setTenMon(congThuc.getThucDon().getTenMon());
        thucDonResponse.setMoTa(congThuc.getThucDon().getMoTa());
        thucDonResponse.setGia(congThuc.getThucDon().getGia());
        // --- CHỖ SỬA LỖI ---
        // Thay vì setLoaiMon, bây giờ bạn cần set DanhMucResponse
        DanhMucResponse danhMucResponse = new DanhMucResponse(); // Tạo DTO DanhMucResponse
        danhMucResponse.setId(congThuc.getThucDon().getDanhMuc().getId()); // Lấy ID của DanhMuc từ ThucDon
        danhMucResponse.setTenDanhMuc(congThuc.getThucDon().getDanhMuc().getTenDanhMuc()); // Lấy tên DanhMuc
        danhMucResponse.setMoTa(congThuc.getThucDon().getDanhMuc().getMoTa()); // Lấy mô tả DanhMuc
        thucDonResponse.setDanhMuc(danhMucResponse); // Gán DanhMucResponse vào ThucDonResponse

        thucDonResponse.setUrlHinhAnh(congThuc.getThucDon().getUrlHinhAnh());
        thucDonResponse.setKhaDung(congThuc.getThucDon().isKhaDung());
        congThucResponse.setThucDon(thucDonResponse);

        // Nguyên vật liệu
        NguyenVatLieuResponse nguyenVatLieuResponse = new NguyenVatLieuResponse();
        nguyenVatLieuResponse.setId(congThuc.getNguyenVatLieu().getId());
        nguyenVatLieuResponse.setTenNguyenLieu(congThuc.getNguyenVatLieu().getTenNguyenLieu());
        nguyenVatLieuResponse.setDonViTinh(congThuc.getNguyenVatLieu().getDonViTinh().name());
        nguyenVatLieuResponse.setSoLuongTonHienTai(congThuc.getNguyenVatLieu().getSoLuongTonHienTai());
        nguyenVatLieuResponse.setMucCanhBaoTonKho(congThuc.getNguyenVatLieu().getMucCanhBaoTonKho());
        congThucResponse.setNguyenVatLieu(nguyenVatLieuResponse);

        congThucResponse.setSoLuongSuDung(congThuc.getSoLuongSuDung());

        return congThucResponse;
    }
}