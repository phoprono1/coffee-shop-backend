// reporting/dto/hr/EmployeeWorkSummary.java
package com.cafemanagement.cafemanagementbackend.reporting.dto.hr;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Duration; // Thêm import này

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeWorkSummary {
    private Long nhanVienId;
    private String tenNhanVien;
    private String chucVu;
    private Long tongSoGioLamViec; // Tổng số giờ làm việc (hoặc Duration)
    private BigDecimal tongLuongDuKien; // Tổng lương dự kiến dựa trên giờ làm
    // Có thể thêm số lần đi muộn, về sớm
}