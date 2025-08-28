// order/dto/vnpay/VnpayPaymentRequest.java (từ frontend gửi lên backend)
package com.cafemanagement.cafemanagementbackend.order.dto.vnpay;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class VnpayPaymentRequest {
    @NotNull(message = "ID đơn hàng không được để trống")
    private Long orderId;

    @NotNull(message = "Số tiền thanh toán không được để trống")
    private BigDecimal amount;

    // Có thể thêm các trường khác nếu frontend muốn tùy chỉnh orderInfo, bankCode...
    private String orderInfo; // Mô tả đơn hàng
    private String ipAddress; // IP của người dùng (có thể lấy từ request)
}