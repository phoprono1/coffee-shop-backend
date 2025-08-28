package com.cafemanagement.cafemanagementbackend.order.dto.thanh_toan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ThanhToanRequest {
    // Không cần donHangId ở đây, nó sẽ được truyền qua path variable hoặc xử lý riêng
    // ID đơn hàng sẽ được truyền qua URL hoặc context

    @NotBlank(message = "Phương thức thanh toán không được để trống")
    private String phuongThucThanhToan; // String để nhận từ client, convert sang Enum

    @NotNull(message = "Số tiền thanh toán không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Số tiền thanh toán phải lớn hơn 0")
    private BigDecimal soTienThanhToan;

    // Không cần thoiGianThanhToan và trangThaiThanhToan, service sẽ tự gán

    // maGiaoDich có thể không bắt buộc tùy phương thức (ví dụ: tiền mặt không có mã)
    private String maGiaoDich;
}