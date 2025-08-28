package com.cafemanagement.cafemanagementbackend.order.dto.khuyen_mai;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class KhuyenMaiRequest {
    @NotBlank(message = "Tên khuyến mãi không được để trống")
    private String tenKhuyenMai;

    private String moTa;

    // Chỉ có một trong hai (phanTramGiamGia hoặc giaTriGiamGiaCoDinh) nên có giá trị
    @DecimalMin(value = "0.0", inclusive = true, message = "Phần trăm giảm giá phải lớn hơn hoặc bằng 0")
    private BigDecimal phanTramGiamGia;

    @DecimalMin(value = "0.0", inclusive = true, message = "Giá trị giảm giá cố định phải lớn hơn hoặc bằng 0")
    private BigDecimal giaTriGiamGiaCoDinh;

    @NotNull(message = "Giá trị tối thiểu áp dụng không được để trống")
    @DecimalMin(value = "0.0", inclusive = true, message = "Giá trị tối thiểu áp dụng phải lớn hơn hoặc bằng 0")
    private BigDecimal giaTriToiThieuApDung;

    @NotNull(message = "Ngày bắt đầu không được để trống")
    private LocalDate ngayBatDau;

    @NotNull(message = "Ngày kết thúc không được để trống")
    // Validator tùy chỉnh để đảm bảo ngayKetThuc > ngayBatDau nếu cần
    private LocalDate ngayKetThuc;

    @NotNull(message = "Trạng thái kích hoạt không được để trống")
    private Boolean trangThaiKichHoat; // Boolean (Wrapper) để có thể là null cho request PUT/PATCH
}