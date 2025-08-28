package com.cafemanagement.cafemanagementbackend.order.enums;

public enum TrangThaiDonHang {
    DANG_CHO,       // Đơn hàng mới tạo, đang chờ pha chế/xử lý
    DANG_PHA_CHE,   // Đang được pha chế/chuẩn bị
    DA_SAN_SANG,    // Đã sẵn sàng phục vụ/giao
    DA_PHUC_VU,     // Đã giao cho khách / khách đã nhận
    DA_THANH_TOAN, // Đã thanh toán (quan trọng cho mô hình thanh toán trước)
    HUY,            // Đã hủy
    HOAN_THANH     // Trạng thái cuối cùng của một đơn hàng thành công (thường sau DA_THANH_TOAN)
}