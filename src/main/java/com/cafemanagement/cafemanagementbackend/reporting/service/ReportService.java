package com.cafemanagement.cafemanagementbackend.reporting.service;

import com.cafemanagement.cafemanagementbackend.employee.entity.ChamCong;
import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.repository.ChamCongRepository;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import com.cafemanagement.cafemanagementbackend.menu.entity.CongThuc;
import com.cafemanagement.cafemanagementbackend.menu.entity.NguyenVatLieu;
import com.cafemanagement.cafemanagementbackend.menu.repository.CongThucRepository;
import com.cafemanagement.cafemanagementbackend.menu.repository.DanhMucRepository;
import com.cafemanagement.cafemanagementbackend.menu.repository.NguyenVatLieuRepository;
import com.cafemanagement.cafemanagementbackend.menu.repository.ThucDonRepository;
import com.cafemanagement.cafemanagementbackend.menu.service.NguyenVatLieuService;
import com.cafemanagement.cafemanagementbackend.order.entity.ChiTietDonHang;
import com.cafemanagement.cafemanagementbackend.order.entity.DonHang;
import com.cafemanagement.cafemanagementbackend.order.entity.ThanhToan;
import com.cafemanagement.cafemanagementbackend.order.enums.TrangThaiDonHang;
import com.cafemanagement.cafemanagementbackend.order.enums.TrangThaiThanhToan;
import com.cafemanagement.cafemanagementbackend.order.repository.DonHangRepository;
import com.cafemanagement.cafemanagementbackend.order.repository.ThanhToanRepository;
import com.cafemanagement.cafemanagementbackend.reporting.dto.hr.EmployeeWorkSummary;
import com.cafemanagement.cafemanagementbackend.reporting.dto.inventory.LowStockWarning;
import com.cafemanagement.cafemanagementbackend.reporting.dto.sales.*;
import com.cafemanagement.cafemanagementbackend.reporting.dto.table.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private final DonHangRepository donHangRepository;
    private final ThanhToanRepository thanhToanRepository;
    private final NguyenVatLieuRepository nguyenVatLieuRepository;
    private final ChamCongRepository chamCongRepository;
    private final NhanVienRepository nhanVienRepository;
    private final DanhMucRepository danhMucRepository;
    private final ThucDonRepository thucDonRepository;
    private final CongThucRepository congThucRepository;
    private final NguyenVatLieuService nguyenVatLieuService;

    public ReportService(DonHangRepository donHangRepository,
                         ThanhToanRepository thanhToanRepository,
                         NguyenVatLieuRepository nguyenVatLieuRepository,
                         ChamCongRepository chamCongRepository,
                         NhanVienRepository nhanVienRepository,
                         DanhMucRepository danhMucRepository,
                         ThucDonRepository thucDonRepository,
                         CongThucRepository congThucRepository,
                         NguyenVatLieuService nguyenVatLieuService) {
        this.donHangRepository = donHangRepository;
        this.thanhToanRepository = thanhToanRepository;
        this.nguyenVatLieuRepository = nguyenVatLieuRepository;
        this.chamCongRepository = chamCongRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.danhMucRepository = danhMucRepository;
        this.thucDonRepository = thucDonRepository;
        this.congThucRepository = congThucRepository;
        this.nguyenVatLieuService = nguyenVatLieuService;
    }

    // --- Báo cáo Doanh thu ---
    public List<DailySalesReport> getDailySales(LocalDate startDate, LocalDate endDate) {
        List<DonHang> completedOrders = donHangRepository.findByThoiGianTaoBetweenAndTrangThaiDonHang(
                startDate.atStartOfDay(),
                endDate.atTime(LocalTime.MAX), // Cuối ngày
                TrangThaiDonHang.DA_THANH_TOAN // Chỉ tính các đơn đã thanh toán
        );

        return completedOrders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getThoiGianTao().toLocalDate(),
                        Collectors.reducing(
                                new DailySalesReport(null, BigDecimal.ZERO, 0L, BigDecimal.ZERO),
                                order -> new DailySalesReport(
                                        order.getThoiGianTao().toLocalDate(),
                                        order.getTongTienThanhToan(),
                                        1L,
                                        order.getTongTienTruocKhuyenMai().subtract(order.getTongTienThanhToan()) // Tính tổng giảm giá
                                ),
                                (dsr1, dsr2) -> new DailySalesReport(
                                        dsr1.getNgay(),
                                        dsr1.getTongDoanhThu().add(dsr2.getTongDoanhThu()),
                                        dsr1.getSoLuongDonHang() + dsr2.getSoLuongDonHang(),
                                        dsr1.getTongGiamGia().add(dsr2.getTongGiamGia())
                                )
                        )
                ))
                .entrySet().stream()
                .map(entry -> {
                    DailySalesReport report = entry.getValue();
                    report.setNgay(entry.getKey()); // Đảm bảo ngày được set lại sau grouping
                    return report;
                })
                .sorted(Comparator.comparing(DailySalesReport::getNgay))
                .collect(Collectors.toList());
    }

    public List<TopSellingItem> getTopSellingItems(LocalDate startDate, LocalDate endDate, int limit) {
        List<DonHang> completedOrders = donHangRepository.findByThoiGianTaoBetweenAndTrangThaiDonHang(
                startDate.atStartOfDay(),
                endDate.atTime(LocalTime.MAX),
                TrangThaiDonHang.DA_THANH_TOAN
        );

        return completedOrders.stream()
                .flatMap(order -> order.getChiTietDonHangs().stream())
                .collect(Collectors.groupingBy(
                        chiTiet -> chiTiet.getThucDon().getId(),
                        Collectors.reducing(
                                new TopSellingItem(null, null, 0L, BigDecimal.ZERO),
                                chiTiet -> new TopSellingItem(
                                        chiTiet.getThucDon().getId(),
                                        chiTiet.getThucDon().getTenMon(),
                                        (long) chiTiet.getSoLuong(),
                                        chiTiet.getGiaBanTaiThoiDiem().multiply(BigDecimal.valueOf(chiTiet.getSoLuong()))
                                ),
                                // SỬA LẠI LOGIC KẾT HỢP Ở ĐÂY
                                (tsi1, tsi2) -> new TopSellingItem(
                                        // Luôn lấy ID và Tên từ bản ghi thứ hai (tsi2), vì nó có dữ liệu thật
                                        // tsi1 có thể là giá trị identity ban đầu (null)
                                        tsi2.getThucDonId(),
                                        tsi2.getTenMon(),
                                        tsi1.getTongSoLuongBan() + tsi2.getTongSoLuongBan(),
                                        tsi1.getTongDoanhThuTuMon().add(tsi2.getTongDoanhThuTuMon())
                                )
                        )
                ))
                .values().stream()
                .sorted(Comparator.comparing(TopSellingItem::getTongSoLuongBan).reversed()) // Sắp xếp giảm dần theo số lượng bán
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<PaymentMethodSales> getPaymentMethodSales(LocalDate startDate, LocalDate endDate) {
        List<ThanhToan> completedPayments = thanhToanRepository.findByThoiGianThanhToanBetweenAndTrangThaiThanhToan(
                startDate.atStartOfDay(),
                endDate.atTime(LocalTime.MAX),
                TrangThaiThanhToan.THANH_CONG // Chỉ tính các giao dịch thành công
        );

        return new ArrayList<>(completedPayments.stream()
                .collect(Collectors.groupingBy(
                        ThanhToan::getPhuongThucThanhToan,
                        Collectors.reducing(
                                new PaymentMethodSales(null, BigDecimal.ZERO, 0L),
                                payment -> new PaymentMethodSales(
                                        payment.getPhuongThucThanhToan().name(),
                                        payment.getSoTienThanhToan(),
                                        1L
                                ),
                                (pms1, pms2) -> new PaymentMethodSales(
                                        // SỬA LẠI Ở ĐÂY
                                        pms2.getPhuongThuc(),
                                        pms1.getTongSoTien().add(pms2.getTongSoTien()),
                                        pms1.getSoLuongGiaoDich() + pms2.getSoLuongGiaoDich()
                                )
                        )
                ))
                .values());
    }

    // --- Báo cáo Kho ---
    public List<LowStockWarning> getLowStockWarnings() {
        return nguyenVatLieuRepository.findAll().stream()
                .filter(nvl -> nvl.getSoLuongTonHienTai().compareTo(nvl.getMucCanhBaoTonKho()) < 0)
                .map(nvl -> new LowStockWarning(
                        nvl.getId(),
                        nvl.getTenNguyenLieu(),
                        nvl.getDonViTinh().name(),
                        nvl.getSoLuongTonHienTai(),
                        nvl.getMucCanhBaoTonKho()
                ))
                .collect(Collectors.toList());
    }

    // --- Báo cáo Nhân sự ---
    public List<EmployeeWorkSummary> getEmployeeWorkSummary(LocalDate startDate, LocalDate endDate) {
        List<NhanVien> allNhanViens = nhanVienRepository.findAll();
        return allNhanViens.stream()
                .map(nv -> {
                    List<ChamCong> chamCongs = chamCongRepository.findByNhanVienAndThoiGianVaoBetween(
                            nv,
                            startDate.atStartOfDay(),
                            endDate.atTime(LocalTime.MAX)
                    );

                    long totalMinutes = chamCongs.stream()
                            .filter(cc -> cc.getThoiGianVao() != null && cc.getThoiGianRa() != null)
                            .mapToLong(cc -> Duration.between(cc.getThoiGianVao(), cc.getThoiGianRa()).toMinutes())
                            .sum();

                    BigDecimal totalHours = BigDecimal.valueOf(totalMinutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
                    BigDecimal expectedSalary = nv.getLuongCoBan().multiply(totalHours);

                    return new EmployeeWorkSummary(
                            nv.getId(),
                            nv.getTen(),
                            nv.getChucVu().name(),
                            totalHours.longValue(), // Có thể chuyển sang double/BigDecimal nếu muốn chính xác hơn
                            expectedSalary
                    );
                })
                .collect(Collectors.toList());
    }

    // --- Báo cáo Lợi nhuận ---
    public List<ItemCostReport> getItemCostReports() {
        return thucDonRepository.findAll().stream()
                .map(thucDon -> {
                    BigDecimal totalIngredientCostPerItem = BigDecimal.ZERO;
                    // Đảm bảo congThucs đã được fetch hoặc tải từ repository
                    List<CongThuc> congThucs = congThucRepository.findByThucDonId(thucDon.getId());

                    for (CongThuc congThuc : congThucs) {
                        NguyenVatLieu nguyenVatLieu = congThuc.getNguyenVatLieu();
                        // Gọi service để lấy giá vốn trung bình
                        BigDecimal donGiaVon = nguyenVatLieuService.getAverageCost(nguyenVatLieu.getId());

                        totalIngredientCostPerItem = totalIngredientCostPerItem.add(
                                congThuc.getSoLuongSuDung().multiply(donGiaVon)
                        );
                    }
                    BigDecimal loiNhuanGopTrenMotMon = thucDon.getGia().subtract(totalIngredientCostPerItem);
                    return new ItemCostReport(
                            thucDon.getId(),
                            thucDon.getTenMon(),
                            thucDon.getGia(),
                            totalIngredientCostPerItem,
                            loiNhuanGopTrenMotMon
                    );
                })
                .collect(Collectors.toList());
    }

    public List<ProfitSummaryReport> getProfitSummary(LocalDate startDate, LocalDate endDate) {
        // Lấy tất cả các đơn hàng đã thanh toán trong khoảng thời gian
        List<DonHang> completedOrders = donHangRepository.findByThoiGianTaoBetweenAndTrangThaiDonHang(
                startDate.atStartOfDay(),
                endDate.atTime(LocalTime.MAX),
                TrangThaiDonHang.DA_THANH_TOAN
        );

        // Nhóm theo ngày và tính tổng doanh thu và tổng chi phí NVL cho mỗi ngày
        return completedOrders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getThoiGianTao().toLocalDate(),
                        Collectors.reducing(
                                new ProfitSummaryReport(null, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                                order -> {
                                    BigDecimal tongChiPhiNVLTrongDonHang = BigDecimal.ZERO;
                                    // Duyệt qua từng chi tiết đơn hàng để tính chi phí NVL
                                    for (ChiTietDonHang chiTiet : order.getChiTietDonHangs()) {
                                        // Lấy món và công thức của món đó
                                        List<CongThuc> congThucs = congThucRepository.findByThucDonId(chiTiet.getThucDon().getId());
                                        for (CongThuc congThuc : congThucs) {
                                            NguyenVatLieu nguyenVatLieu = congThuc.getNguyenVatLieu();
                                            BigDecimal donGiaVon = nguyenVatLieuService.getAverageCost(nguyenVatLieu.getId()); // Giá vốn trung bình

                                            BigDecimal soLuongCanTru = congThuc.getSoLuongSuDung().multiply(BigDecimal.valueOf(chiTiet.getSoLuong()));
                                            tongChiPhiNVLTrongDonHang = tongChiPhiNVLTrongDonHang.add(soLuongCanTru.multiply(donGiaVon));
                                        }
                                    }
                                    return new ProfitSummaryReport(
                                            order.getThoiGianTao().toLocalDate(),
                                            order.getTongTienThanhToan(),
                                            tongChiPhiNVLTrongDonHang,
                                            BigDecimal.ZERO // Lợi nhuận gộp sẽ được tính sau
                                    );
                                },
                                (psr1, psr2) -> {
                                    BigDecimal totalRevenue = psr1.getTongDoanhThu().add(psr2.getTongDoanhThu());
                                    BigDecimal totalCost = psr1.getTongChiPhiNguyenVatLieu().add(psr2.getTongChiPhiNguyenVatLieu());
                                    return new ProfitSummaryReport(
                                            psr1.getNgay(),
                                            totalRevenue,
                                            totalCost,
                                            BigDecimal.ZERO // Sẽ tính sau
                                    );
                                }
                        )
                ))
                .entrySet().stream()
                .map(entry -> {
                    ProfitSummaryReport report = entry.getValue();
                    report.setNgay(entry.getKey());
                    report.setTongLoiNhuanGop(report.getTongDoanhThu().subtract(report.getTongChiPhiNguyenVatLieu()));
                    return report;
                })
                .sorted(Comparator.comparing(ProfitSummaryReport::getNgay))
                .collect(Collectors.toList());
    }

    // --- Báo cáo Chi tiết Doanh thu & Đơn hàng ---
    public List<CategorySalesReport> getCategorySales(LocalDate startDate, LocalDate endDate) {
        List<DonHang> completedOrders = donHangRepository.findByThoiGianTaoBetweenAndTrangThaiDonHang(
                startDate.atStartOfDay(),
                endDate.atTime(LocalTime.MAX),
                TrangThaiDonHang.DA_THANH_TOAN
        );

        return completedOrders.stream()
                .flatMap(order -> order.getChiTietDonHangs().stream())
                .collect(Collectors.groupingBy(
                        chiTiet -> chiTiet.getThucDon().getDanhMuc().getId(),
                        Collectors.reducing(
                                new CategorySalesReport(null, null, BigDecimal.ZERO, 0L),
                                chiTiet -> new CategorySalesReport(
                                        chiTiet.getThucDon().getDanhMuc().getId(),
                                        chiTiet.getThucDon().getDanhMuc().getTenDanhMuc(),
                                        chiTiet.getGiaBanTaiThoiDiem().multiply(BigDecimal.valueOf(chiTiet.getSoLuong())),
                                        (long) chiTiet.getSoLuong()
                                ),
                                (csr1, csr2) -> new CategorySalesReport(
                                        // SỬA LẠI Ở ĐÂY
                                        csr2.getDanhMucId(),
                                        csr2.getTenDanhMuc(),
                                        csr1.getTongDoanhThu().add(csr2.getTongDoanhThu()),
                                        csr1.getTongSoLuongMonBan() + csr2.getTongSoLuongMonBan()
                                )
                        )
                ))
                .values().stream()
                .sorted(Comparator.comparing(CategorySalesReport::getTongDoanhThu).reversed())
                .collect(Collectors.toList());
    }

    public List<StaffSalesReport> getStaffSales(LocalDate startDate, LocalDate endDate) {
        List<DonHang> completedOrders = donHangRepository.findByThoiGianTaoBetweenAndTrangThaiDonHang(
                startDate.atStartOfDay(),
                endDate.atTime(LocalTime.MAX),
                TrangThaiDonHang.DA_THANH_TOAN
        );

        return completedOrders.stream()
                .collect(Collectors.groupingBy(
                        DonHang::getNhanVienTao,
                        Collectors.reducing(
                                new StaffSalesReport(null, null, null, BigDecimal.ZERO, 0L),
                                order -> new StaffSalesReport(
                                        order.getNhanVienTao().getId(),
                                        order.getNhanVienTao().getTen(),
                                        order.getNhanVienTao().getChucVu().name(),
                                        order.getTongTienThanhToan(),
                                        1L
                                ),
                                // SỬA LẠI LOGIC KẾT HỢP Ở ĐÂY
                                (ssr1, ssr2) -> new StaffSalesReport(
                                        // Luôn lấy thông tin nhân viên từ bản ghi thứ hai (ssr2)
                                        ssr2.getNhanVienId(),
                                        ssr2.getTenNhanVien(),
                                        ssr2.getChucVu(),
                                        // Gộp các số liệu
                                        ssr1.getTongDoanhThuTaoDon().add(ssr2.getTongDoanhThuTaoDon()),
                                        ssr1.getSoLuongDonHangTao() + ssr2.getSoLuongDonHangTao()
                                )
                        )
                ))
                .values().stream()
                .sorted(Comparator.comparing(StaffSalesReport::getTongDoanhThuTaoDon).reversed())
                .collect(Collectors.toList());
    }

    // --- Báo cáo Hiệu suất Bàn ---
    public List<TableUsageReport> getTableUsage(LocalDate startDate, LocalDate endDate) {
        List<DonHang> completedOrders = donHangRepository.findByThoiGianTaoBetweenAndTrangThaiDonHang(
                startDate.atStartOfDay(),
                endDate.atTime(LocalTime.MAX),
                TrangThaiDonHang.DA_THANH_TOAN
        );

        // Lọc chỉ các đơn hàng có bàn được gán
        return completedOrders.stream()
                .filter(order -> order.getBan() != null)
                .collect(Collectors.groupingBy(
                        DonHang::getBan, // Group by Ban
                        Collectors.reducing(
                                new TableUsageReport(null, null, null, 0L, Duration.ZERO),
                                order -> {
                                    Duration duration = Duration.between(order.getThoiGianTao(), order.getThoiGianCapNhat()); // Thời gian từ tạo đến hoàn thành
                                    return new TableUsageReport(
                                            order.getBan().getId(),
                                            order.getBan().getSoBan(),
                                            order.getBan().getViTri().name(),
                                            1L, // Mỗi đơn hàng là 1 lần sử dụng
                                            duration
                                    );
                                },
                                (tur1, tur2) -> new TableUsageReport(
                                        tur1.getBanId(),
                                        tur1.getSoBan(),
                                        tur1.getViTri(),
                                        tur1.getSoLanSuDung() + tur2.getSoLanSuDung(),
                                        tur1.getTongThoiGianSuDung().plus(tur2.getTongThoiGianSuDung())
                                )
                        )
                ))
                .values().stream()
                .sorted(Comparator.comparing(TableUsageReport::getSoLanSuDung).reversed())
                .collect(Collectors.toList());
    }
}