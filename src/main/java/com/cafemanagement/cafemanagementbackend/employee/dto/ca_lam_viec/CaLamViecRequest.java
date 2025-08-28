package com.cafemanagement.cafemanagementbackend.employee.dto.ca_lam_viec;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

@Data
public class CaLamViecRequest {
    @NotNull(message = "Tên ca không được để trống")
    private String tenCa;

    @NotNull(message = "Giờ bắt đầu không được để trống")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime gioBatDau;

    @NotNull(message = "Giờ kết thúc không được để trống")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime gioKetThuc;
}
