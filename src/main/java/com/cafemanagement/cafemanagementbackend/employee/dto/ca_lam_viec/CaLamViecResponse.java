package com.cafemanagement.cafemanagementbackend.employee.dto.ca_lam_viec;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalTime;

@Data
public class CaLamViecResponse {
    private Integer id;
    private String tenCa;
    @JsonFormat(pattern = "HH:mm")
    private LocalTime gioBatDau;
    @JsonFormat(pattern = "HH:mm")
    private LocalTime gioKetThuc;
}
