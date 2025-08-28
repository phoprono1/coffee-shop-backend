// menu/dto/danh_muc/DanhMucRequest.java
package com.cafemanagement.cafemanagementbackend.menu.dto.danh_muc;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DanhMucRequest {
    @NotBlank(message = "Tên danh mục không được để trống")
    private String tenDanhMuc;

    private String moTa;
}