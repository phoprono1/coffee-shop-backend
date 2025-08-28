package com.cafemanagement.cafemanagementbackend.order.dto.chi_tiet_don_hang;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChiTietDonHangRequest {
    @NotNull(message = "ID món ăn/đồ uống không được để trống")
    private Long thucDonId;

    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    private int soLuong;

    // Không cần giaBanTaiThoiDiem, service sẽ tự động lấy từ ThucDon
    // Không cần donHangId, nó sẽ được gán tự động khi tạo DonHang

    private String ghiChuTuyChinh;
}