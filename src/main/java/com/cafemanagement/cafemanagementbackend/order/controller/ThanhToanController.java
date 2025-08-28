package com.cafemanagement.cafemanagementbackend.order.controller;

import com.cafemanagement.cafemanagementbackend.order.dto.thanh_toan.ThanhToanRequest;
import com.cafemanagement.cafemanagementbackend.order.dto.thanh_toan.ThanhToanResponse;
import com.cafemanagement.cafemanagementbackend.order.dto.vnpay.VnpayPaymentRequest;
import com.cafemanagement.cafemanagementbackend.order.dto.vnpay.VnpayPaymentResponse;
import com.cafemanagement.cafemanagementbackend.order.service.ThanhToanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/thanh-toan")
@Tag(name = "Quản lý Thanh toán", description = "API quản lý các giao dịch thanh toán cho đơn hàng")
public class ThanhToanController {
    private final ThanhToanService thanhToanService;

    public ThanhToanController(ThanhToanService thanhToanService) {
        this.thanhToanService = thanhToanService;
    }

    @Operation(summary = "Xử lý một giao dịch thanh toán cho đơn hàng")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Thanh toán thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Lỗi nghiệp vụ (ví dụ: số tiền không hợp lệ, đơn hàng đã thanh toán)"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng")
    })
    @PostMapping("/{orderId}") // orderId là ID của đơn hàng cần thanh toán
    @PreAuthorize("hasAnyRole('QUAN_LY', 'THU_NGAN')") // Chỉ quản lý hoặc thu ngân mới được xử lý thanh toán
    public ResponseEntity<ThanhToanResponse> processPayment(@PathVariable Long orderId,
                                                            @Valid @RequestBody ThanhToanRequest request) {
        ThanhToanResponse thanhToanResponse = thanhToanService.processPayment(orderId, request);
        return new ResponseEntity<>(thanhToanResponse, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy tất cả các giao dịch thanh toán (dành cho quản lý)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<ThanhToanResponse>> getAllThanhToan() {
        List<ThanhToanResponse> thanhToanResponses = thanhToanService.getAllThanhToan();
        return ResponseEntity.ok(thanhToanResponses);
    }

    @Operation(summary = "Lấy thông tin giao dịch thanh toán theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy giao dịch thanh toán"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy giao dịch thanh toán"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'THU_NGAN')") // Quản lý hoặc thu ngân có thể xem chi tiết
    public ResponseEntity<ThanhToanResponse> getThanhToanById(@PathVariable Long id) {
        ThanhToanResponse thanhToanResponse = thanhToanService.getThanhToanById(id);
        return ResponseEntity.ok(thanhToanResponse);
    }

    @Operation(summary = "Lấy tất cả giao dịch thanh toán của một đơn hàng")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
    })
    @GetMapping("/don-hang/{orderId}")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'THU_NGAN', 'NHAN_VIEN_PHA_CHE')") // NV Pha chế có thể xem lịch sử thanh toán của đơn hàng
    public ResponseEntity<List<ThanhToanResponse>> getThanhToanByDonHangId(@PathVariable Long orderId) {
        List<ThanhToanResponse> thanhToanResponses = thanhToanService.getThanhToanByDonHangId(orderId);
        return ResponseEntity.ok(thanhToanResponses);
    }

    @Operation(summary = "Khởi tạo yêu cầu thanh toán VNPAY QR Code")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "URL thanh toán VNPAY được tạo thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ / Lỗi nghiệp vụ (ví dụ: đơn hàng đã thanh toán)"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng")
    })
    @PostMapping("/vnpay-qr/init")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'THU_NGAN')") // Nhân viên thu ngân/quản lý có thể tạo yêu cầu này
    public ResponseEntity<VnpayPaymentResponse> initiateVnpayQrPayment(@Valid @RequestBody VnpayPaymentRequest request,
                                                                       HttpServletRequest httpRequest) throws UnsupportedEncodingException {
        String ipAddress = request.getIpAddress() != null ? request.getIpAddress() : httpRequest.getRemoteAddr();
        VnpayPaymentResponse response = thanhToanService.initiateVnpayQrPayment(request, ipAddress);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Endpoint nhận IPN (Instant Payment Notification) từ VNPAY",
            description = "VNPAY sẽ tự động gọi endpoint này để thông báo kết quả giao dịch. KHÔNG GỌI TRỰC TIẾP TỪ FRONTEND!")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Đã nhận và xử lý IPN thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu IPN không hợp lệ"),
    })
    @GetMapping("/vnpay-ipn") // VNPAY thường gọi GET cho IPN. Có thể là POST tùy cấu hình VNPAY.
    @ResponseBody
    @ResponseStatus(HttpStatus.OK) // Luôn trả về 200 OK để VNPAY biết đã nhận được
    public String handleVnpayIpn(HttpServletRequest request) {
        // VNPAY thường gửi các tham số qua query string
        Map<String, String> vnp_Params = new HashMap<>();
        Enumeration<String> parameterNames = request.getParameterNames();
        while (parameterNames.hasMoreElements()) {
            String paramName = parameterNames.nextElement();
            vnp_Params.put(paramName, request.getParameter(paramName));
        }

        try {
            thanhToanService.handleVnpayIpnCallback(vnp_Params, request);
            return "{\"RspCode\":\"00\",\"Message\":\"Confirm Success\"}"; // Phản hồi theo format của VNPAY
        } catch (Exception e) {
            // Log lỗi chi tiết ở đây
            System.err.println("Error processing VNPAY IPN: " + e.getMessage());
            return "{\"RspCode\":\"99\",\"Message\":\"" + e.getMessage() + "\"}"; // Phản hồi lỗi
        }
    }

    // THÊM ENDPOINT MỚI NÀY
    @Operation(summary = "Endpoint nhận dữ liệu từ Return URL của VNPAY (DÙNG CHO TEST/DEV)",
            description = "Frontend sẽ gọi endpoint này với các tham số từ URL của VNPAY để cập nhật trạng thái đơn hàng.")
    @PostMapping("/vnpay-return")
    @PreAuthorize("hasAnyRole('QUAN_LY', 'THU_NGAN')") // Phải là người dùng đã đăng nhập
    public ResponseEntity<VnpayPaymentResponse> handleVnpayReturn(@RequestBody Map<String, String> vnp_Params, HttpServletRequest request) {
        try {
            // Tái sử dụng logic của IPN, nhưng bây giờ nó được kích hoạt bởi frontend
            // VnpayUtil và HttpServletRequest có thể không cần thiết nếu FE gửi đủ params
            VnpayPaymentResponse response = thanhToanService.handleVnpayIpnCallback(vnp_Params, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error processing VNPAY Return: " + e.getMessage());
            // Trả về một lỗi rõ ràng cho frontend
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new VnpayPaymentResponse(null, null, null, e.getMessage(), "99"));
        }
    }
}