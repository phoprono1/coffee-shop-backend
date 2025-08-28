package com.cafemanagement.cafemanagementbackend.menu.dto.cong_thuc;

import com.cafemanagement.cafemanagementbackend.menu.dto.nguyen_vat_lieu.NguyenVatLieuResponse;
import com.cafemanagement.cafemanagementbackend.menu.dto.thuc_don.ThucDonResponse;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CongThucResponse {
    private Long id;
    private ThucDonResponse thucDon;
    private NguyenVatLieuResponse nguyenVatLieu;
    private BigDecimal soLuongSuDung;
}
