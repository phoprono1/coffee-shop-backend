// reporting/dto/ItemCostReport.java
package com.cafemanagement.cafemanagementbackend.reporting.dto.sales;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemCostReport {
    private Long thucDonId;
    private String tenMon;
    private BigDecimal giaBan;
    private BigDecimal tongChiPhiNguyenVatLieu; // Tổng chi phí NVL cho món đó (trên 1 đơn vị)
    private BigDecimal loiNhuanGopTrenMotMon; // Lợi nhuận = GiaBan - TongChiPhiNguyenVatLieu
}