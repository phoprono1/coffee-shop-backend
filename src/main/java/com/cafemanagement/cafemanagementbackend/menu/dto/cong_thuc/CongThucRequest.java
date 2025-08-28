package com.cafemanagement.cafemanagementbackend.menu.dto.cong_thuc;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CongThucRequest {
    @NotNull(message = "ID thực đơn không được để trống")
    private Long thucDonId;

    @NotNull(message = "ID nguyên vật liệu không được để trống")
    private Long nguyenVatLieuId;

    @NotNull(message = "Số lượng sử dụng không được để trống")
    private BigDecimal soLuongSuDung;
}
