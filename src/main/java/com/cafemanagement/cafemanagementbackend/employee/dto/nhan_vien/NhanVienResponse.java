package com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class NhanVienResponse {
    private long id;
    private String ten;
    private String email;
    private String sdt;
    private String chucVu;
    private LocalDate ngayVaoLam;
    private BigDecimal luongCoBan;
}
