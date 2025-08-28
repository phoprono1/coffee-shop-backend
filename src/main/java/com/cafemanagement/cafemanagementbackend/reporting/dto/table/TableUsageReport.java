// reporting/dto/table/TableUsageReport.java
package com.cafemanagement.cafemanagementbackend.reporting.dto.table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Duration;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableUsageReport {
    private Long banId;
    private String soBan;
    private String viTri;
    private Long soLanSuDung; // Số lần bàn có khách
    private Duration tongThoiGianSuDung; // Tổng thời gian bàn có khách
}