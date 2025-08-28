package com.cafemanagement.cafemanagementbackend.inventory.service;

import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienResponse;
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import com.cafemanagement.cafemanagementbackend.inventory.dto.chi_tiet_phieu_nhap_kho.ChiTietPhieuNhapKhoRequest;
import com.cafemanagement.cafemanagementbackend.inventory.dto.chi_tiet_phieu_nhap_kho.ChiTietPhieuNhapKhoResponse;
import com.cafemanagement.cafemanagementbackend.inventory.dto.nha_cung_cap.NhaCungCapResponse;
import com.cafemanagement.cafemanagementbackend.inventory.dto.phieu_nhap_kho.PhieuNhapKhoRequest;
import com.cafemanagement.cafemanagementbackend.inventory.dto.phieu_nhap_kho.PhieuNhapKhoResponse;
import com.cafemanagement.cafemanagementbackend.inventory.entity.ChiTietPhieuNhapKho;
import com.cafemanagement.cafemanagementbackend.inventory.entity.NhaCungCap;
import com.cafemanagement.cafemanagementbackend.inventory.entity.PhieuNhapKho;
import com.cafemanagement.cafemanagementbackend.inventory.repository.NhaCungCapRepository;
import com.cafemanagement.cafemanagementbackend.inventory.repository.PhieuNhapKhoRepository;
import com.cafemanagement.cafemanagementbackend.menu.dto.nguyen_vat_lieu.NguyenVatLieuResponse;
import com.cafemanagement.cafemanagementbackend.menu.entity.NguyenVatLieu;
import com.cafemanagement.cafemanagementbackend.menu.repository.NguyenVatLieuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PhieuNhapKhoService {
    private final PhieuNhapKhoRepository phieuNhapKhoRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final NhanVienRepository nhanVienRepository;
    private final NguyenVatLieuRepository nguyenVatLieuRepository;

    public PhieuNhapKhoService(PhieuNhapKhoRepository phieuNhapKhoRepository,
                               NhaCungCapRepository nhaCungCapRepository,
                               NhanVienRepository nhanVienRepository,
                               NguyenVatLieuRepository nguyenVatLieuRepository) {
        this.phieuNhapKhoRepository = phieuNhapKhoRepository;
        this.nhaCungCapRepository = nhaCungCapRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.nguyenVatLieuRepository = nguyenVatLieuRepository;
    }

    @Transactional
    public PhieuNhapKhoResponse createPhieuNhapKho(PhieuNhapKhoRequest request) {
        PhieuNhapKho phieuNhapKho = new PhieuNhapKho();

        NhaCungCap nhaCungCap = nhaCungCapRepository.findById(request.getNhaCungCapId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà cung cấp với ID: " + request.getNhaCungCapId()));
        phieuNhapKho.setNhaCungCap(nhaCungCap);

        NhanVien nhanVienNhap = nhanVienRepository.findById(request.getNhanVienId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + request.getNhanVienId()));
        phieuNhapKho.setNhanVienNhap(nhanVienNhap);

        phieuNhapKho.setNgayNhap(request.getNgayNhap());
        phieuNhapKho.setGhiChu(request.getGhiChu());

        BigDecimal tongTienNhap = BigDecimal.ZERO;
        List<ChiTietPhieuNhapKho> chiTietList = new ArrayList<>();

        for (ChiTietPhieuNhapKhoRequest chiTietRequest : request.getChiTietPhieuNhapKhos()) {
            NguyenVatLieu nguyenVatLieu = nguyenVatLieuRepository.findById(chiTietRequest.getNguyenVatLieuId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy nguyên vật liệu với ID: " + chiTietRequest.getNguyenVatLieuId()));

            ChiTietPhieuNhapKho chiTiet = new ChiTietPhieuNhapKho();
            chiTiet.setPhieuNhapKho(phieuNhapKho); // Gán phiếu nhập kho cha
            chiTiet.setNguyenVatLieu(nguyenVatLieu);
            chiTiet.setSoLuongNhap(chiTietRequest.getSoLuongNhap());
            chiTiet.setDonGiaNhap(chiTietRequest.getDonGiaNhap());

            chiTietList.add(chiTiet);
            tongTienNhap = tongTienNhap.add(
                    chiTietRequest.getSoLuongNhap().multiply(chiTietRequest.getDonGiaNhap())
            );

            // Cập nhật số lượng tồn kho của NguyenVatLieu
            nguyenVatLieu.setSoLuongTonHienTai(nguyenVatLieu.getSoLuongTonHienTai().add(chiTietRequest.getSoLuongNhap()));
            nguyenVatLieuRepository.save(nguyenVatLieu); // Lưu lại NguyenVatLieu đã cập nhật
        }

        phieuNhapKho.setChiTietPhieuNhapKhos(chiTietList);
        phieuNhapKho.setTongTienNhap(tongTienNhap);

        PhieuNhapKho savedPhieuNhapKho = phieuNhapKhoRepository.save(phieuNhapKho);
        return mapToResponse(savedPhieuNhapKho);
    }

    public List<PhieuNhapKhoResponse> getAllPhieuNhapKho() {
        return phieuNhapKhoRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public PhieuNhapKhoResponse getPhieuNhapKhoById(Long id) {
        PhieuNhapKho phieuNhapKho = phieuNhapKhoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu nhập kho với ID: " + id));
        return mapToResponse(phieuNhapKho);
    }

    // Cập nhật phiếu nhập kho có thể phức tạp nếu muốn cho phép sửa chi tiết
    // Hiện tại, đơn giản là cập nhật thông tin chung, không sửa chi tiết
    // Nếu muốn sửa chi tiết, cần logic thêm/bớt/sửa ChiTietPhieuNhapKho và cập nhật tồn kho ngược lại.
    // Tạm thời, không cho phép cập nhật chi tiết đã nhập để tránh phức tạp logic tồn kho.
    @Transactional
    public PhieuNhapKhoResponse updatePhieuNhapKho(Long id, PhieuNhapKhoRequest request) {
        PhieuNhapKho existingPhieuNhapKho = phieuNhapKhoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu nhập kho với ID: " + id));

        // Logic cập nhật chỉ cho phép thay đổi ghi chú, hoặc nhà cung cấp (nếu cần)
        // Việc sửa chi tiết phiếu nhập kho (số lượng/đơn giá) phức tạp vì phải hoàn tác tồn kho cũ và cập nhật mới.
        // Tốt nhất là không cho phép sửa chi tiết, nếu sai thì tạo phiếu bù trừ hoặc tạo phiếu nhập mới.

        NhaCungCap nhaCungCap = nhaCungCapRepository.findById(request.getNhaCungCapId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà cung cấp với ID: " + request.getNhaCungCapId()));
        existingPhieuNhapKho.setNhaCungCap(nhaCungCap);

        existingPhieuNhapKho.setNgayNhap(request.getNgayNhap());
        existingPhieuNhapKho.setGhiChu(request.getGhiChu());

        // Tổng tiền có thể cần được tính lại nếu bạn cho phép sửa chi tiết
        // Nhưng nếu không sửa chi tiết, nó giữ nguyên hoặc bạn có thể không cần gửi nó trong request update.

        PhieuNhapKho updatedPhieuNhapKho = phieuNhapKhoRepository.save(existingPhieuNhapKho);
        return mapToResponse(updatedPhieuNhapKho);
    }


    @Transactional
    public void deletePhieuNhapKho(Long id) {
        // Cần hoàn tác số lượng tồn kho khi xóa phiếu nhập
        PhieuNhapKho phieuNhapKho = phieuNhapKhoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu nhập kho với ID: " + id));

        // Hoàn tác số lượng tồn kho của các nguyên vật liệu
        for (ChiTietPhieuNhapKho chiTiet : phieuNhapKho.getChiTietPhieuNhapKhos()) {
            NguyenVatLieu nguyenVatLieu = chiTiet.getNguyenVatLieu();
            nguyenVatLieu.setSoLuongTonHienTai(nguyenVatLieu.getSoLuongTonHienTai().subtract(chiTiet.getSoLuongNhap()));
            nguyenVatLieuRepository.save(nguyenVatLieu);
        }

        phieuNhapKhoRepository.deleteById(id);
    }


    // Helper method to map Entity to Response DTO
    private PhieuNhapKhoResponse mapToResponse(PhieuNhapKho phieuNhapKho) {
        PhieuNhapKhoResponse response = new PhieuNhapKhoResponse();
        response.setId(phieuNhapKho.getId());

        NhaCungCapResponse nhaCungCapResponse = new NhaCungCapResponse();
        nhaCungCapResponse.setId(phieuNhapKho.getNhaCungCap().getId());
        nhaCungCapResponse.setTenNhaCungCap(phieuNhapKho.getNhaCungCap().getTenNhaCungCap());
        nhaCungCapResponse.setDiaChi(phieuNhapKho.getNhaCungCap().getDiaChi());
        nhaCungCapResponse.setSoDienThoai(phieuNhapKho.getNhaCungCap().getSoDienThoai());
        nhaCungCapResponse.setEmail(phieuNhapKho.getNhaCungCap().getEmail());
        response.setNhaCungCap(nhaCungCapResponse);

        // Ánh xạ Nhân viên nhập
        NhanVien nhanVienNhap = phieuNhapKho.getNhanVienNhap();
        NhanVienResponse nhanVienResponse = new NhanVienResponse();
        nhanVienResponse.setId(nhanVienNhap.getId());
        nhanVienResponse.setTen(nhanVienNhap.getTen());
        nhanVienResponse.setEmail(nhanVienNhap.getEmail());
        nhanVienResponse.setSdt(nhanVienNhap.getSdt());
        nhanVienResponse.setChucVu(nhanVienNhap.getChucVu().name());
        nhanVienResponse.setNgayVaoLam(nhanVienNhap.getNgayVaoLam());
        nhanVienResponse.setLuongCoBan(nhanVienNhap.getLuongCoBan());
        response.setNhanVienNhap(nhanVienResponse);

        response.setNgayNhap(phieuNhapKho.getNgayNhap());
        response.setTongTienNhap(phieuNhapKho.getTongTienNhap());
        response.setGhiChu(phieuNhapKho.getGhiChu());

        // Ánh xạ ChiTietPhieuNhapKho
        if (phieuNhapKho.getChiTietPhieuNhapKhos() != null && !phieuNhapKho.getChiTietPhieuNhapKhos().isEmpty()) {
            List<ChiTietPhieuNhapKhoResponse> chiTietResponses = phieuNhapKho.getChiTietPhieuNhapKhos().stream()
                    .map(this::mapChiTietToResponse)
                    .collect(Collectors.toList());
            response.setChiTietPhieuNhapKhos(chiTietResponses);
        } else {
            response.setChiTietPhieuNhapKhos(new ArrayList<>());
        }

        return response;
    }

    // Helper method để ánh xạ ChiTietPhieuNhapKho Entity sang DTO
    private ChiTietPhieuNhapKhoResponse mapChiTietToResponse(ChiTietPhieuNhapKho chiTietPhieuNhapKho) {
        ChiTietPhieuNhapKhoResponse chiTietResponse = new ChiTietPhieuNhapKhoResponse();
        chiTietResponse.setId(chiTietPhieuNhapKho.getId());
        chiTietResponse.setSoLuongNhap(chiTietPhieuNhapKho.getSoLuongNhap());
        chiTietResponse.setDonGiaNhap(chiTietPhieuNhapKho.getDonGiaNhap());

        // Ánh xạ NguyenVatLieu (trong ChiTietPhieuNhapKho)
        NguyenVatLieu nguyenVatLieu = chiTietPhieuNhapKho.getNguyenVatLieu();
        NguyenVatLieuResponse nguyenVatLieuResponse = new NguyenVatLieuResponse();
        nguyenVatLieuResponse.setId(nguyenVatLieu.getId());
        nguyenVatLieuResponse.setTenNguyenLieu(nguyenVatLieu.getTenNguyenLieu());
        nguyenVatLieuResponse.setDonViTinh(nguyenVatLieu.getDonViTinh().name());
        nguyenVatLieuResponse.setSoLuongTonHienTai(nguyenVatLieu.getSoLuongTonHienTai());
        nguyenVatLieuResponse.setMucCanhBaoTonKho(nguyenVatLieu.getMucCanhBaoTonKho());
        chiTietResponse.setNguyenVatLieu(nguyenVatLieuResponse);

        return chiTietResponse;
    }
}