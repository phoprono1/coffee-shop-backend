// reporting/dto/sales/CategorySalesReport.java
package com.cafemanagement.cafemanagementbackend.reporting.dto.sales;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategorySalesReport {
    private Long danhMucId;
    private String tenDanhMuc;
    private BigDecimal tongDoanhThu;
    private Long tongSoLuongMonBan;
}