package com.cafemanagement.cafemanagementbackend.order.service;

import com.cafemanagement.cafemanagementbackend.order.dto.don_hang.DonHangResponse;
import com.cafemanagement.cafemanagementbackend.order.dto.thanh_toan.ThanhToanRequest;
import com.cafemanagement.cafemanagementbackend.order.dto.thanh_toan.ThanhToanResponse;
import com.cafemanagement.cafemanagementbackend.order.dto.vnpay.VnpayPaymentRequest;
import com.cafemanagement.cafemanagementbackend.order.dto.vnpay.VnpayPaymentResponse;
import com.cafemanagement.cafemanagementbackend.order.entity.DonHang;
import com.cafemanagement.cafemanagementbackend.order.entity.ThanhToan;
import com.cafemanagement.cafemanagementbackend.order.enums.PhuongThucThanhToan;
import com.cafemanagement.cafemanagementbackend.order.enums.TrangThaiDonHang;
import com.cafemanagement.cafemanagementbackend.order.enums.TrangThaiThanhToan;
import com.cafemanagement.cafemanagementbackend.order.repository.DonHangRepository;
import com.cafemanagement.cafemanagementbackend.order.repository.ThanhToanRepository;
import com.cafemanagement.cafemanagementbackend.security.VnpayUtil;
import com.cafemanagement.cafemanagementbackend.table.entity.Ban;
import com.cafemanagement.cafemanagementbackend.table.enums.TrangThaiBan;
import com.cafemanagement.cafemanagementbackend.table.repository.BanRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ThanhToanService {
    private final ThanhToanRepository thanhToanRepository;
    private final DonHangRepository donHangRepository;
    private final BanRepository banRepository; // Cần để cập nhật trạng thái bàn
    private final VnpayUtil vnpayUtil; // <-- Thêm VnpayUtil


    public ThanhToanService(ThanhToanRepository thanhToanRepository,
                            DonHangRepository donHangRepository,
                            BanRepository banRepository,
                            VnpayUtil vnpayUtil) {
        this.thanhToanRepository = thanhToanRepository;
        this.donHangRepository = donHangRepository;
        this.banRepository = banRepository;
        this.vnpayUtil = vnpayUtil;
    }

    @Transactional
    public ThanhToanResponse processPayment(Long orderId, ThanhToanRequest request) {
        DonHang donHang = donHangRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + orderId));

        // Kiểm tra trạng thái đơn hàng: Chỉ cho phép thanh toán đơn hàng đang chờ hoặc đã sẵn sàng
        if (donHang.getTrangThaiDonHang() == TrangThaiDonHang.DA_THANH_TOAN ||
                donHang.getTrangThaiDonHang() == TrangThaiDonHang.HUY ||
                donHang.getTrangThaiDonHang() == TrangThaiDonHang.HOAN_THANH) {
            throw new RuntimeException("Không thể thanh toán cho đơn hàng ở trạng thái: " + donHang.getTrangThaiDonHang().name());
        }

        // Lấy phương thức thanh toán từ request
        PhuongThucThanhToan phuongThuc;
        try {
            phuongThuc = PhuongThucThanhToan.valueOf(request.getPhuongThucThanhToan().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Phương thức thanh toán không hợp lệ: " + request.getPhuongThucThanhToan() + ". Các phương thức hợp lệ: " + List.of(PhuongThucThanhToan.values()));
        }

        // Kiểm tra số tiền thanh toán
        BigDecimal soTienThanhToan = request.getSoTienThanhToan();
        if (soTienThanhToan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Số tiền thanh toán phải lớn hơn 0.");
        }

        // Tạo bản ghi thanh toán
        ThanhToan thanhToan = new ThanhToan();
        thanhToan.setDonHang(donHang);
        thanhToan.setPhuongThucThanhToan(phuongThuc);
        thanhToan.setSoTienThanhToan(soTienThanhToan);
        thanhToan.setThoiGianThanhToan(LocalDateTime.now());
        thanhToan.setMaGiaoDich(request.getMaGiaoDich()); // Có thể null

        // Mặc định trạng thái thanh toán thành công cho các phương thức thủ công
        thanhToan.setTrangThaiThanhToan(TrangThaiThanhToan.THANH_CONG);

        // Lưu bản ghi thanh toán
        ThanhToan savedThanhToan = thanhToanRepository.save(thanhToan);

        // Cập nhật trạng thái đơn hàng
        donHang.setTrangThaiDonHang(TrangThaiDonHang.DA_THANH_TOAN);
        donHang.setThoiGianCapNhat(LocalDateTime.now());
        donHangRepository.save(donHang);

        // Cập nhật trạng thái bàn (nếu đơn hàng có bàn và đã thanh toán xong)
        if (donHang.getBan() != null) {
            Ban ban = donHang.getBan();
            // Đảm bảo bàn được tải (vì là LAZY)
            ban = banRepository.findById(ban.getId()).orElseThrow(() -> new RuntimeException("Bàn không tồn tại."));

            ban.setTrangThaiBan(TrangThaiBan.CAN_DON); // Chuyển sang trạng thái "Cần dọn dẹp"
            banRepository.save(ban);
        }

        return mapToResponse(savedThanhToan);
    }

    public List<ThanhToanResponse> getAllThanhToan() {
        return thanhToanRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public ThanhToanResponse getThanhToanById(Long id) {
        ThanhToan thanhToan = thanhToanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch thanh toán với ID: " + id));
        return mapToResponse(thanhToan);
    }

    public List<ThanhToanResponse> getThanhToanByDonHangId(Long donHangId) {
        return thanhToanRepository.findByDonHangId(donHangId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public VnpayPaymentResponse initiateVnpayQrPayment(VnpayPaymentRequest request, String ipAddress) throws UnsupportedEncodingException {
        DonHang donHang = donHangRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + request.getOrderId()));

        // Kiểm tra trạng thái đơn hàng trước khi tạo yêu cầu thanh toán
        if (donHang.getTrangThaiDonHang() == TrangThaiDonHang.DA_THANH_TOAN ||
                donHang.getTrangThaiDonHang() == TrangThaiDonHang.HUY ||
                donHang.getTrangThaiDonHang() == TrangThaiDonHang.HOAN_THANH) {
            throw new RuntimeException("Không thể tạo yêu cầu thanh toán cho đơn hàng ở trạng thái: " + donHang.getTrangThaiDonHang().name());
        }

        // Tạo một mã giao dịch duy nhất cho VNPAY (có thể dùng orderId + timestamp)
        String txnRef = donHang.getId() + "_" + System.currentTimeMillis();
        String orderInfo = "Thanh toan don hang " + donHang.getId(); // Hoặc request.getOrderInfo() nếu FE gửi

        // Tạo URL thanh toán từ VnpayUtil
        String vnpayUrl = vnpayUtil.createPaymentUrl(
                request.getAmount().longValue(), // VNPAY API thường nhận Long cho amount
                orderInfo,
                txnRef,
                ipAddress
        );

        // Tùy chọn: Lưu một bản ghi ThanhToan ở trạng thái DANG_CHO/DANG_XO_LY ngay tại đây
        // Điều này giúp theo dõi các yêu cầu thanh toán chưa hoàn tất.
        ThanhToan thanhToan = new ThanhToan();
        thanhToan.setDonHang(donHang);
        thanhToan.setPhuongThucThanhToan(PhuongThucThanhToan.QR_CODE);
        thanhToan.setSoTienThanhToan(request.getAmount());
        thanhToan.setThoiGianThanhToan(LocalDateTime.now());
        thanhToan.setMaGiaoDich(txnRef); // Lưu mã giao dịch của hệ thống mình
        thanhToan.setTrangThaiThanhToan(TrangThaiThanhToan.DANG_CHO); // Trạng thái chờ

        thanhToanRepository.save(thanhToan);

        // Cập nhật trạng thái đơn hàng (tùy chọn, ví dụ: sang DANG_CHO_THANH_TOAN)
        // donHang.setTrangThaiDonHang(TrangThaiDonHang.DANG_CHO_THANH_TOAN);
        // donHangRepository.save(donHang);


        return new VnpayPaymentResponse(vnpayUrl, String.valueOf(donHang.getId()), txnRef, "Yeu cau thanh toan VNPAY da duoc khoi tao", "00");
    }

    // --- Phương thức xử lý IPN Callback từ VNPAY ---
    @Transactional
    public VnpayPaymentResponse handleVnpayIpnCallback(Map<String, String> vnp_Params, HttpServletRequest request) throws UnsupportedEncodingException {
        // Log tất cả các tham số nhận được từ VNPAY để debug
        System.out.println("VNPAY IPN Callback received. Params: " + vnp_Params);

        // 1. Xác minh chữ ký (hash)
        boolean isValidHash = vnpayUtil.validateHash(vnp_Params);
        if (!isValidHash) {
            return new VnpayPaymentResponse(null, null, null, "Chu ky khong hop le", "97"); // Mã 97: Invalid signature
        }

        // 2. Lấy thông tin giao dịch từ VNPAY
        String vnp_ResponseCode = vnp_Params.get("vnp_ResponseCode");
        String vnp_TransactionStatus = vnp_Params.get("vnp_TransactionStatus");
        String vnp_TxnRef = vnp_Params.get("vnp_TxnRef"); // Mã giao dịch của hệ thống mình
        long vnp_Amount = Long.parseLong(vnp_Params.get("vnp_Amount")) / 100; // Số tiền (chia 100 để về đúng đơn vị)
        String vnp_TransactionNo = vnp_Params.get("vnp_TransactionNo"); // Mã giao dịch bên VNPAY
        String vnp_PayDate = vnp_Params.get("vnp_PayDate"); // Thời gian thanh toán bên VNPAY

        // Tách orderId từ vnp_TxnRef (ví dụ: orderId_timestamp)
        Long orderId = Long.parseLong(vnp_TxnRef.split("_")[0]);

        DonHang donHang = donHangRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng trong IPN: " + orderId));

        // Tìm bản ghi ThanhToan tương ứng đã được tạo khi khởi tạo yêu cầu thanh toán
        // Hoặc tạo mới nếu bạn không lưu trước đó
        ThanhToan thanhToan = thanhToanRepository.findByDonHangId(donHang.getId()).stream()
                .filter(t -> Objects.equals(t.getMaGiaoDich(), vnp_TxnRef) && t.getTrangThaiThanhToan() == TrangThaiThanhToan.DANG_CHO)
                .findFirst()
                .orElseGet(() -> {
                    // Nếu không tìm thấy bản ghi đang chờ, tạo bản ghi mới (ví dụ nếu IPN đến trước response)
                    ThanhToan newThanhToan = new ThanhToan();
                    newThanhToan.setDonHang(donHang);
                    newThanhToan.setPhuongThucThanhToan(PhuongThucThanhToan.QR_CODE);
                    newThanhToan.setSoTienThanhToan(BigDecimal.valueOf(vnp_Amount));
                    newThanhToan.setThoiGianThanhToan(LocalDateTime.now());
                    newThanhToan.setMaGiaoDich(vnp_TxnRef); // Mã giao dịch của hệ thống mình
                    return newThanhToan;
                });


        // 3. Xử lý kết quả giao dịch
        if ("00".equals(vnp_ResponseCode) && "00".equals(vnp_TransactionStatus)) { // Giao dịch thành công
            // Kiểm tra số tiền
            if (thanhToan.getSoTienThanhToan().compareTo(BigDecimal.valueOf(vnp_Amount)) != 0) {
                return new VnpayPaymentResponse(null, String.valueOf(orderId), vnp_TxnRef, "Sai so tien", "04"); // Mã 04: Invalid amount
            }

            // Kiểm tra trạng thái đơn hàng của bạn để tránh cập nhật lại
            if (donHang.getTrangThaiDonHang() == TrangThaiDonHang.DA_THANH_TOAN) {
                return new VnpayPaymentResponse(null, String.valueOf(orderId), vnp_TxnRef, "Don hang da duoc thanh toan", "02"); // Mã 02: Order already confirmed
            }

            thanhToan.setTrangThaiThanhToan(TrangThaiThanhToan.THANH_CONG);
            thanhToanRepository.save(thanhToan);

            donHang.setTrangThaiDonHang(TrangThaiDonHang.DA_THANH_TOAN);
            donHang.setThoiGianCapNhat(LocalDateTime.now());
            donHangRepository.save(donHang);

            // Cập nhật trạng thái bàn
            if (donHang.getBan() != null) {
                Ban ban = donHang.getBan();
                ban = banRepository.findById(ban.getId()).orElseThrow(() -> new RuntimeException("Bàn không tồn tại."));
                ban.setTrangThaiBan(TrangThaiBan.CAN_DON);
                banRepository.save(ban);
            }
            return new VnpayPaymentResponse(null, String.valueOf(orderId), vnp_TxnRef, "Giao dich thanh cong", "00"); // Mã 00: Success
        } else { // Giao dịch thất bại
            thanhToan.setTrangThaiThanhToan(TrangThaiThanhToan.THAT_BAI);
            thanhToanRepository.save(thanhToan);
            // Không thay đổi trạng thái đơn hàng nếu thất bại (hoặc có thể chuyển sang TRANG_THAI_DON_HANG.THANH_TOAN_THAT_BAI nếu có)
            return new VnpayPaymentResponse(null, String.valueOf(orderId), vnp_TxnRef, "Giao dich that bai", "99"); // Mã 99: Unknown error (hoặc mã lỗi VNPAY tương ứng)
        }
    }

    // Map Entity to Response DTO
    private ThanhToanResponse mapToResponse(ThanhToan thanhToan) {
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