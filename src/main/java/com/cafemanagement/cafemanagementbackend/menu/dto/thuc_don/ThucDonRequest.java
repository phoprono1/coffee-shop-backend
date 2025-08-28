// menu/dto/thuc_don/ThucDonRequest.java
package com.cafemanagement.cafemanagementbackend.menu.dto.thuc_don;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ThucDonRequest {
    @NotBlank(message = "Tên món không được để trống")
    private String tenMon;

    private String moTa;

    @NotNull(message = "Giá không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
    private BigDecimal gia;

    // Thay thế @NotBlank String loaiMon; bằng danhMucId
    @NotNull(message = "ID danh mục không được để trống")
    private Long danhMucId;

    @NotBlank(message = "URL hình ảnh không được để trống")
    private String urlHinhAnh; // Validation URL sẽ làm trong service hoặc dùng custom validator

    @NotNull(message = "Trạng thái khả dụng không được để trống")
    private Boolean khaDung;
}