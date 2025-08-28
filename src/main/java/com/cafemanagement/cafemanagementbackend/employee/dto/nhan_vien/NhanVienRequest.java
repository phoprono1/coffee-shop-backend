package com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class NhanVienRequest {
    @NotBlank(message = "Tên nhân viên không được để trống")
    private String ten;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "email không hợp lệ")
    private String email;

    private String sdt;

    @NotBlank(message = "Chức vụ không được để trống")
    private String chucVu;

    @NotNull(message = "Ngày vào làm không được để trống")
    private LocalDate ngayVaoLam;

    @NotNull(message = "Lương cơ bản không được để trống")
    private BigDecimal luongCoBan;

    @Size(min = 6, message = "Mật khẩu phải có ý nhất 6 ký tự")
    private String matKhau;
}
