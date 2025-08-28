// reporting/dto/sales/PaymentMethodSales.java
package com.cafemanagement.cafemanagementbackend.reporting.dto.sales;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodSales {
    private String phuongThuc;
    private BigDecimal tongSoTien;
    private Long soLuongGiaoDich;
}