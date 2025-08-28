package com.cafemanagement.cafemanagementbackend.table.dto.ban;

import lombok.Data;

@Data
public class BanResponse {
    private Long id;
    private String soBan;
    private String viTri;
    private Integer sucChua;
    private String trangThaiBan;
}