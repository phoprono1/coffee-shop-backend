package com.cafemanagement.cafemanagementbackend.reporting.controller;

import com.cafemanagement.cafemanagementbackend.reporting.dto.hr.EmployeeWorkSummary;
import com.cafemanagement.cafemanagementbackend.reporting.dto.inventory.LowStockWarning;
import com.cafemanagement.cafemanagementbackend.reporting.dto.sales.*;
import com.cafemanagement.cafemanagementbackend.reporting.dto.table.TableUsageReport;
import com.cafemanagement.cafemanagementbackend.reporting.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "Báo cáo & Thống kê", description = "API cung cấp các báo cáo và thống kê kinh doanh")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // --- API Báo cáo Doanh thu ---
    @Operation(summary = "Lấy báo cáo doanh thu hàng ngày trong một khoảng thời gian")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy báo cáo thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping("/sales/daily")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<DailySalesReport>> getDailySales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailySalesReport> reports = reportService.getDailySales(startDate, endDate);
        return ResponseEntity.ok(reports);
    }

    @Operation(summary = "Lấy danh sách các món bán chạy nhất trong một khoảng thời gian")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy báo cáo thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping("/sales/top-selling-items")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<TopSellingItem>> getTopSellingItems(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "10") int limit) {
        List<TopSellingItem> reports = reportService.getTopSellingItems(startDate, endDate, limit);
        return ResponseEntity.ok(reports);
    }

    @Operation(summary = "Lấy báo cáo doanh thu theo phương thức thanh toán trong một khoảng thời gian")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy báo cáo thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping("/sales/by-payment-method")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<PaymentMethodSales>> getPaymentMethodSales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<PaymentMethodSales> reports = reportService.getPaymentMethodSales(startDate, endDate);
        return ResponseEntity.ok(reports);
    }

    // --- API Báo cáo Lợi nhuận ---
    @Operation(summary = "Lấy báo cáo chi phí nguyên vật liệu cho từng món (lợi nhuận gộp trên mỗi món)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy báo cáo thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping("/profit/item-cost")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<ItemCostReport>> getItemCostReports() {
        List<ItemCostReport> reports = reportService.getItemCostReports();
        return ResponseEntity.ok(reports);
    }

    @Operation(summary = "Lấy báo cáo tổng quan lợi nhuận gộp theo khoảng thời gian")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy báo cáo thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping("/profit/summary")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<ProfitSummaryReport>> getProfitSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<ProfitSummaryReport> reports = reportService.getProfitSummary(startDate, endDate);
        return ResponseEntity.ok(reports);
    }

    // --- API Báo cáo Chi tiết Doanh thu & Đơn hàng ---
    @Operation(summary = "Lấy báo cáo doanh thu theo danh mục món ăn/đồ uống")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy báo cáo thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping("/sales/category")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<CategorySalesReport>> getCategorySales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<CategorySalesReport> reports = reportService.getCategorySales(startDate, endDate);
        return ResponseEntity.ok(reports);
    }

    @Operation(summary = "Lấy báo cáo doanh thu theo nhân viên tạo đơn")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy báo cáo thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping("/sales/staff")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<StaffSalesReport>> getStaffSales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<StaffSalesReport> reports = reportService.getStaffSales(startDate, endDate);
        return ResponseEntity.ok(reports);
    }

    // --- API Báo cáo Hiệu suất Bàn ---
    @Operation(summary = "Lấy báo cáo tần suất và thời gian sử dụng bàn")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy báo cáo thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping("/table/usage")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<TableUsageReport>> getTableUsage(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<TableUsageReport> reports = reportService.getTableUsage(startDate, endDate);
        return ResponseEntity.ok(reports);
    }

    // --- API Báo cáo Kho ---
    @Operation(summary = "Lấy danh sách các nguyên vật liệu có tồn kho thấp (dưới mức cảnh báo)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy báo cáo thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping("/inventory/low-stock")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<LowStockWarning>> getLowStockWarnings() {
        List<LowStockWarning> reports = reportService.getLowStockWarnings();
        return ResponseEntity.ok(reports);
    }

    // --- API Báo cáo Nhân sự ---
    @Operation(summary = "Lấy báo cáo tổng quan giờ làm và lương dự kiến của nhân viên trong một khoảng thời gian")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy báo cáo thành công"),
            @ApiResponse(responseCode = "403", description = "Không có quyền truy cập (chỉ QUAN_LY)"),
    })
    @GetMapping("/hr/work-summary")
    @PreAuthorize("hasRole('QUAN_LY')")
    public ResponseEntity<List<EmployeeWorkSummary>> getEmployeeWorkSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<EmployeeWorkSummary> reports = reportService.getEmployeeWorkSummary(startDate, endDate);
        return ResponseEntity.ok(reports);
    }
}