// menu/dto/danh_muc/DanhMucResponse.java
package com.cafemanagement.cafemanagementbackend.menu.dto.danh_muc;

import lombok.Data;

@Data
public class DanhMucResponse {
    private Long id;
    private String tenDanhMuc;
    private String moTa;
}