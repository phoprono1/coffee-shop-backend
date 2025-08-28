// order/dto/vnpay/VnpayPaymentResponse.java (backend trả về cho frontend)
package com.cafemanagement.cafemanagementbackend.order.dto.vnpay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VnpayPaymentResponse {
    private String vnpayUrl; // URL mà frontend sẽ điều hướng/hiển thị QR
    private String orderId; // ID đơn hàng của hệ thống mình
    private String vnpayTxnRef; // Mã giao dịch của VNPAY
    private String message; // Thông báo
    private String code; // Mã code (ví dụ: 00 = thành công)
}