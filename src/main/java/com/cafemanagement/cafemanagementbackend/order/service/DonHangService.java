package com.cafemanagement.cafemanagementbackend.order.service;

import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienResponse;
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import com.cafemanagement.cafemanagementbackend.menu.dto.danh_muc.DanhMucResponse; // <-- THÊM DÒNG NÀY
import com.cafemanagement.cafemanagementbackend.menu.dto.thuc_don.ThucDonResponse;
import com.cafemanagement.cafemanagementbackend.menu.entity.CongThuc;
import com.cafemanagement.cafemanagementbackend.menu.entity.NguyenVatLieu;
import com.cafemanagement.cafemanagementbackend.menu.entity.ThucDon;
import com.cafemanagement.cafemanagementbackend.menu.repository.CongThucRepository;
import com.cafemanagement.cafemanagementbackend.menu.repository.NguyenVatLieuRepository;
import com.cafemanagement.cafemanagementbackend.menu.repository.ThucDonRepository;
import com.cafemanagement.cafemanagementbackend.order.dto.chi_tiet_don_hang.ChiTietDonHangRequest;
import com.cafemanagement.cafemanagementbackend.order.dto.chi_tiet_don_hang.ChiTietDonHangResponse;
import com.cafemanagement.cafemanagementbackend.order.dto.don_hang.DonHangRequest;
import com.cafemanagement.cafemanagementbackend.order.dto.don_hang.DonHangResponse;
import com.cafemanagement.cafemanagementbackend.order.dto.khuyen_mai.KhuyenMaiResponse;
import com.cafemanagement.cafemanagementbackend.order.dto.thanh_toan.ThanhToanResponse;
import com.cafemanagement.cafemanagementbackend.order.entity.ChiTietDonHang;
import com.cafemanagement.cafemanagementbackend.order.entity.DonHang;
import com.cafemanagement.cafemanagementbackend.order.entity.KhuyenMai;
import com.cafemanagement.cafemanagementbackend.order.entity.ThanhToan;
import com.cafemanagement.cafemanagementbackend.order.enums.TrangThaiDonHang;
import com.cafemanagement.cafemanagementbackend.order.repository.DonHangRepository;
import com.cafemanagement.cafemanagementbackend.table.dto.ban.BanResponse;
import com.cafemanagement.cafemanagementbackend.table.entity.Ban;
import com.cafemanagement.cafemanagementbackend.table.enums.TrangThaiBan;
import com.cafemanagement.cafemanagementbackend.table.repository.BanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DonHangService {
    private final DonHangRepository donHangRepository;
    private final NhanVienRepository nhanVienRepository;
    private final BanRepository banRepository;
    private final ThucDonRepository thucDonRepository;
    private final KhuyenMaiService khuyenMaiService;
    private final NguyenVatLieuRepository nguyenVatLieuRepository;
    private final CongThucRepository congThucRepository;

    public DonHangService(DonHangRepository donHangRepository,
                          NhanVienRepository nhanVienRepository,
                          BanRepository banRepository,
                          ThucDonRepository thucDonRepository,
                          KhuyenMaiService khuyenMaiService,
                          NguyenVatLieuRepository nguyenVatLieuRepository,
                          CongThucRepository congThucRepository) {
        this.donHangRepository = donHangRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.banRepository = banRepository;
        this.thucDonRepository = thucDonRepository;
        this.khuyenMaiService = khuyenMaiService;
        this.nguyenVatLieuRepository = nguyenVatLieuRepository;
        this.congThucRepository = congThucRepository;
    }

    @Transactional
    public DonHangResponse createDonHang(DonHangRequest request) {
        DonHang donHang = new DonHang();

        // 1. Lấy thông tin Nhân viên tạo đơn hàng
        NhanVien nhanVienTao = nhanVienRepository.findById(request.getNhanVienId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + request.getNhanVienId()));
        donHang.setNhanVienTao(nhanVienTao);

        // 2. Lấy thông tin Bàn (nếu có)
        if (request.getBanId() != null) {
            Ban ban = banRepository.findById(request.getBanId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bàn với ID: " + request.getBanId()));

            if (ban.getTrangThaiBan() == TrangThaiBan.CO_KHACH || ban.getTrangThaiBan() == TrangThaiBan.CAN_DON) {
                throw new RuntimeException("Bàn " + ban.getSoBan() + " không khả dụng để đặt hàng.");
            }
            donHang.setBan(ban);
            ban.setTrangThaiBan(TrangThaiBan.CO_KHACH);
            banRepository.save(ban);
        } else {
            donHang.setBan(null);
        }

        // 3. Khởi tạo thời gian và trạng thái ban đầu
        donHang.setThoiGianTao(LocalDateTime.now());
        donHang.setThoiGianCapNhat(LocalDateTime.now());
        donHang.setTrangThaiDonHang(TrangThaiDonHang.DANG_CHO);

        // 4. Xử lý ChiTietDonHang và tính toán tổng tiền trước khuyến mãi
        BigDecimal tongTienTruocKhuyenMai = BigDecimal.ZERO;
        List<ChiTietDonHang> chiTietList = new ArrayList<>();

        for (ChiTietDonHangRequest chiTietRequest : request.getChiTietDonHangs()) {
            ThucDon thucDon = thucDonRepository.findById(chiTietRequest.getThucDonId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy món ăn/đồ uống với ID: " + chiTietRequest.getThucDonId()));

            if (!thucDon.isKhaDung()) {
                throw new RuntimeException("Món " + thucDon.getTenMon() + " hiện không khả dụng.");
            }

            ChiTietDonHang chiTiet = new ChiTietDonHang();
            chiTiet.setDonHang(donHang);
            chiTiet.setThucDon(thucDon);
            chiTiet.setSoLuong(chiTietRequest.getSoLuong());
            chiTiet.setGiaBanTaiThoiDiem(thucDon.getGia());
            chiTiet.setGhiChuTuyChinh(chiTietRequest.getGhiChuTuyChinh());

            chiTietList.add(chiTiet);
            tongTienTruocKhuyenMai = tongTienTruocKhuyenMai.add(
                    thucDon.getGia().multiply(BigDecimal.valueOf(chiTietRequest.getSoLuong()))
            );
        }

        donHang.setChiTietDonHangs(chiTietList);
        donHang.setTongTienTruocKhuyenMai(tongTienTruocKhuyenMai);

        // 5. Áp dụng Khuyến mãi (nếu có)
        BigDecimal tongTienSauKhuyenMai = tongTienTruocKhuyenMai;
        if (request.getKhuyenMaiId() != null) {
            Optional<KhuyenMai> khuyenMaiOptional = khuyenMaiService.getActiveKhuyenMaiById(request.getKhuyenMaiId());
            if (khuyenMaiOptional.isPresent()) {
                KhuyenMai khuyenMai = khuyenMaiOptional.get();

                // Kiểm tra giá trị tối thiểu áp dụng
                if (tongTienTruocKhuyenMai.compareTo(khuyenMai.getGiaTriToiThieuApDung()) >= 0) {
                    donHang.setKhuyenMai(khuyenMai);

                    if (khuyenMai.getPhanTramGiamGia() != null) {
                        BigDecimal giamGia = tongTienTruocKhuyenMai
                                .multiply(khuyenMai.getPhanTramGiamGia())
                                .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
                        tongTienSauKhuyenMai = tongTienTruocKhuyenMai.subtract(giamGia);
                    } else if (khuyenMai.getGiaTriGiamGiaCoDinh() != null) {
                        tongTienSauKhuyenMai = tongTienTruocKhuyenMai.subtract(khuyenMai.getGiaTriGiamGiaCoDinh());
                        if (tongTienSauKhuyenMai.compareTo(BigDecimal.ZERO) < 0) {
                            tongTienSauKhuyenMai = BigDecimal.ZERO;
                        }
                    }
                } else {
                    System.out.println("Khuyến mãi '" + khuyenMai.getTenKhuyenMai() + "' không áp dụng được vì đơn hàng chưa đạt giá trị tối thiểu.");
                }
            } else {
                System.out.println("Không tìm thấy khuyến mãi hoạt động với ID: " + request.getKhuyenMaiId());
            }
        }
        donHang.setTongTienThanhToan(tongTienSauKhuyenMai);

        // 6. Lưu đơn hàng
        DonHang savedDonHang = donHangRepository.save(donHang);

        return mapToResponse(savedDonHang);
    }

    public List<DonHangResponse> getAllDonHang() {
        return donHangRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public DonHangResponse getDonHangById(Long id) {
        DonHang donHang = donHangRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + id));
        return mapToResponse(donHang);
    }

    @Transactional
    public DonHangResponse updateTrangThaiDonHang(Long id, String newStatusString) {
        DonHang donHang = donHangRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + id));

        TrangThaiDonHang oldStatus = donHang.getTrangThaiDonHang();
        TrangThaiDonHang newStatus;
        try {
            newStatus = TrangThaiDonHang.valueOf(newStatusString.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Trạng thái đơn hàng không hợp lệ: " + newStatusString + ". Các trạng thái hợp lệ: " + List.of(TrangThaiDonHang.values()));
        }

        if ((oldStatus != TrangThaiDonHang.DA_PHUC_VU && oldStatus != TrangThaiDonHang.HOAN_THANH && oldStatus != TrangThaiDonHang.DA_THANH_TOAN) &&
                (newStatus == TrangThaiDonHang.DA_PHUC_VU || newStatus == TrangThaiDonHang.DA_THANH_TOAN || newStatus == TrangThaiDonHang.HOAN_THANH)) {

            truKhoNguyenVatLieu(donHang);
        } else if (newStatus == TrangThaiDonHang.HUY) {
            if (oldStatus == TrangThaiDonHang.DA_PHUC_VU || oldStatus == TrangThaiDonHang.DA_THANH_TOAN || oldStatus == TrangThaiDonHang.HOAN_THANH) {
                // throw new RuntimeException("Không thể hủy đơn hàng đã được phục vụ/thanh toán. Vui lòng thực hiện nghiệp vụ hoàn trả.");
                // hoanTacKhoNguyenVatLieu(donHang);
            }
        }

        donHang.setTrangThaiDonHang(newStatus);
        donHang.setThoiGianCapNhat(LocalDateTime.now());
        DonHang updatedDonHang = donHangRepository.save(donHang);
        return mapToResponse(updatedDonHang);
    }

    @Transactional
    public DonHangResponse assignTableToOrder(Long orderId, Long banId) {
        DonHang donHang = donHangRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + orderId));

        if (donHang.getBan() != null) {
            throw new RuntimeException("Đơn hàng đã được gán bàn: " + donHang.getBan().getSoBan());
        }

        Ban ban = banRepository.findById(banId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bàn với ID: " + banId));

        if (ban.getTrangThaiBan() == TrangThaiBan.CO_KHACH || ban.getTrangThaiBan() == TrangThaiBan.CAN_DON) {
            throw new RuntimeException("Bàn " + ban.getSoBan() + " không khả dụng để gán cho đơn hàng.");
        }

        donHang.setBan(ban);
        donHang.setThoiGianCapNhat(LocalDateTime.now());
        DonHang updatedDonHang = donHangRepository.save(donHang);

        ban.setTrangThaiBan(TrangThaiBan.CO_KHACH);
        banRepository.save(ban);

        return mapToResponse(updatedDonHang);
    }

    @Transactional
    public void deleteDonHang(Long id) {
        if (!donHangRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy đơn hàng với ID: " + id);
        }
        donHangRepository.deleteById(id);
    }

    @Transactional
    protected void truKhoNguyenVatLieu(DonHang donHang) { // <-- Đổi private thành protected
        if (donHang.getChiTietDonHangs() == null || donHang.getChiTietDonHangs().isEmpty()) {
            return;
        }

        for (ChiTietDonHang chiTiet : donHang.getChiTietDonHangs()) {
            final ThucDon thucDonFinal = thucDonRepository.findById(chiTiet.getThucDon().getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy món ăn/đồ uống từ chi tiết đơn hàng: " + chiTiet.getThucDon().getId()));


            List<CongThuc> congThucs = congThucRepository.findByThucDonId(thucDonFinal.getId());

            if (congThucs.isEmpty()) {
                System.out.println("Cảnh báo: Món '" + thucDonFinal.getTenMon() + "' không có công thức, không thể trừ kho nguyên vật liệu.");
                continue;
            }

            for (CongThuc congThuc : congThucs) {
                final NguyenVatLieu nguyenVatLieuFinal = nguyenVatLieuRepository.findById(congThuc.getNguyenVatLieu().getId())
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy nguyên vật liệu trong công thức: " + congThuc.getNguyenVatLieu().getId()));

                BigDecimal soLuongCanTru = congThuc.getSoLuongSuDung().multiply(BigDecimal.valueOf(chiTiet.getSoLuong()));

                if (nguyenVatLieuFinal.getSoLuongTonHienTai().compareTo(soLuongCanTru) < 0) {
                    System.err.println("Lỗi tồn kho: Không đủ '" + nguyenVatLieuFinal.getTenNguyenLieu() + "' để hoàn thành đơn hàng " + donHang.getId() + ". Cần: " + soLuongCanTru + ", Tồn kho: " + nguyenVatLieuFinal.getSoLuongTonHienTai());
                    throw new RuntimeException("Không đủ nguyên vật liệu: " + nguyenVatLieuFinal.getTenNguyenLieu() + " (cần " + soLuongCanTru + ", hiện có " + nguyenVatLieuFinal.getSoLuongTonHienTai() + ")");
                }

                nguyenVatLieuFinal.setSoLuongTonHienTai(nguyenVatLieuFinal.getSoLuongTonHienTai().subtract(soLuongCanTru));
                nguyenVatLieuRepository.save(nguyenVatLieuFinal);
                System.out.println("Đã trừ kho: " + soLuongCanTru + " " + nguyenVatLieuFinal.getDonViTinh().name() + " của " + nguyenVatLieuFinal.getTenNguyenLieu() + " cho đơn hàng " + donHang.getId());
            }
        }
    }

    // Helper method to map Entity to Response DTO
    private DonHangResponse mapToResponse(DonHang donHang) {
        DonHangResponse response = new DonHangResponse();
        response.setId(donHang.getId());

        // Ánh xạ Bàn (có thể null)
        if (donHang.getBan() != null) {
            BanResponse banResponse = new BanResponse();
            banResponse.setId(donHang.getBan().getId());
            banResponse.setSoBan(donHang.getBan().getSoBan());
            banResponse.setViTri(donHang.getBan().getViTri().name());
            banResponse.setSucChua(donHang.getBan().getSucChua());
            banResponse.setTrangThaiBan(donHang.getBan().getTrangThaiBan().name());
            response.setBan(banResponse);
        } else {
            response.setBan(null);
        }

        // Ánh xạ Nhân viên tạo
        NhanVienResponse nhanVienResponse = new NhanVienResponse();
        nhanVienResponse.setId(donHang.getNhanVienTao().getId());
        nhanVienResponse.setTen(donHang.getNhanVienTao().getTen());
        nhanVienResponse.setEmail(donHang.getNhanVienTao().getEmail());
        nhanVienResponse.setSdt(donHang.getNhanVienTao().getSdt());
        nhanVienResponse.setChucVu(donHang.getNhanVienTao().getChucVu().name());
        nhanVienResponse.setNgayVaoLam(donHang.getNhanVienTao().getNgayVaoLam());
        nhanVienResponse.setLuongCoBan(donHang.getNhanVienTao().getLuongCoBan());
        response.setNhanVienTao(nhanVienResponse);

        response.setThoiGianTao(donHang.getThoiGianTao());
        response.setThoiGianCapNhat(donHang.getThoiGianCapNhat());
        response.setTongTienTruocKhuyenMai(donHang.getTongTienTruocKhuyenMai());
        response.setTongTienThanhToan(donHang.getTongTienThanhToan());
        response.setTrangThaiDonHang(donHang.getTrangThaiDonHang().name());

        // Ánh xạ KhuyenMai (có thể null)
        if (donHang.getKhuyenMai() != null) {
            KhuyenMaiResponse khuyenMaiResponse = new KhuyenMaiResponse();
            khuyenMaiResponse.setId(donHang.getKhuyenMai().getId());
            khuyenMaiResponse.setTenKhuyenMai(donHang.getKhuyenMai().getTenKhuyenMai());
            khuyenMaiResponse.setMoTa(donHang.getKhuyenMai().getMoTa());
            khuyenMaiResponse.setPhanTramGiamGia(donHang.getKhuyenMai().getPhanTramGiamGia());
            khuyenMaiResponse.setGiaTriGiamGiaCoDinh(donHang.getKhuyenMai().getGiaTriGiamGiaCoDinh());
            khuyenMaiResponse.setGiaTriToiThieuApDung(donHang.getKhuyenMai().getGiaTriToiThieuApDung());
            khuyenMaiResponse.setNgayBatDau(donHang.getKhuyenMai().getNgayBatDau());
            khuyenMaiResponse.setNgayKetThuc(donHang.getKhuyenMai().getNgayKetThuc());
            khuyenMaiResponse.setTrangThaiKichHoat(donHang.getKhuyenMai().isTrangThaiKichHoat());
            response.setKhuyenMai(khuyenMaiResponse);
        } else {
            response.setKhuyenMai(null);
        }

        // Ánh xạ ChiTietDonHang
        if (donHang.getChiTietDonHangs() != null && !donHang.getChiTietDonHangs().isEmpty()) {
            List<ChiTietDonHangResponse> chiTietResponses = donHang.getChiTietDonHangs().stream()
                    .map(this::mapChiTietToResponse)
                    .collect(Collectors.toList());
            response.setChiTietDonHangs(chiTietResponses);
        } else {
            response.setChiTietDonHangs(new ArrayList<>());
        }

        // Ánh xạ ThanhToan
        if (donHang.getThanhToans() != null && !donHang.getThanhToans().isEmpty()) {
            List<ThanhToanResponse> thanhToanResponses = donHang.getThanhToans().stream()
                    .map(this::mapThanhToanToResponse)
                    .collect(Collectors.toList());
            response.setThanhToans(thanhToanResponses);
        } else {
            response.setThanhToans(new ArrayList<>());
        }

        return response;
    }

    // Helper method để ánh xạ ChiTietDonHang Entity sang DTO
    private ChiTietDonHangResponse mapChiTietToResponse(ChiTietDonHang chiTietDonHang) {
        ChiTietDonHangResponse chiTietResponse = new ChiTietDonHangResponse();
        chiTietResponse.setId(chiTietDonHang.getId());
        chiTietResponse.setSoLuong(chiTietDonHang.getSoLuong());
        chiTietResponse.setGiaBanTaiThoiDiem(chiTietDonHang.getGiaBanTaiThoiDiem());
        chiTietResponse.setGhiChuTuyChinh(chiTietDonHang.getGhiChuTuyChinh());

        // Ánh xạ ThucDon (trong ChiTietDonHang)
        ThucDonResponse thucDonResponse = new ThucDonResponse();
        thucDonResponse.setId(chiTietDonHang.getThucDon().getId());
        thucDonResponse.setTenMon(chiTietDonHang.getThucDon().getTenMon());
        thucDonResponse.setMoTa(chiTietDonHang.getThucDon().getMoTa());
        thucDonResponse.setGia(chiTietDonHang.getThucDon().getGia());
        // LỖI Ở ĐÂY: `thucDonResponse.setLoaiMon` không còn tồn tại
        DanhMucResponse danhMucResponse = new DanhMucResponse(); // Tạo DTO DanhMucResponse
        danhMucResponse.setId(chiTietDonHang.getThucDon().getDanhMuc().getId()); // Lấy ID của DanhMuc từ ThucDon
        danhMucResponse.setTenDanhMuc(chiTietDonHang.getThucDon().getDanhMuc().getTenDanhMuc()); // Lấy tên DanhMuc
        danhMucResponse.setMoTa(chiTietDonHang.getThucDon().getDanhMuc().getMoTa()); // Lấy mô tả DanhMuc
        thucDonResponse.setDanhMuc(danhMucResponse); // Gán DanhMucResponse vào ThucDonResponse
        thucDonResponse.setUrlHinhAnh(chiTietDonHang.getThucDon().getUrlHinhAnh());
        thucDonResponse.setKhaDung(chiTietDonHang.getThucDon().isKhaDung());
        chiTietResponse.setThucDon(thucDonResponse);

        return chiTietResponse;
    }

    // Helper method để ánh xạ ThanhToan Entity sang DTO
    private ThanhToanResponse mapThanhToanToResponse(ThanhToan thanhToan) {
        ThanhToanResponse response = new ThanhToanResponse();
        response.setId(thanhToan.getId());
        response.setPhuongThucThanhToan(thanhToan.getPhuongThucThanhToan().name());
        response.setSoTienThanhToan(thanhToan.getSoTienThanhToan());
        response.setThoiGianThanhToan(thanhToan.getThoiGianThanhToan());
        response.setTrangThaiThanhToan(thanhToan.getTrangThaiThanhToan().name());
        response.setMaGiaoDich(thanhToan.getMaGiaoDich());
        return response;
    }
}