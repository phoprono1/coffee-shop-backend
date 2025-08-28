package com.cafemanagement.cafemanagementbackend.order.enums;

public enum TrangThaiThanhToan {
    DANG_CHO,       // Đang chờ xác nhận từ cổng thanh toán
    THANH_CONG,     // Giao dịch thành công
    THAT_BAI,       // Giao dịch thất bại
    HOAN_TIEN,      // Đã hoàn tiền
    MOT_PHAN        // Thanh toán một phần (nếu hỗ trợ)
}
