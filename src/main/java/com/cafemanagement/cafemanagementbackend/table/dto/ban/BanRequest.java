package com.cafemanagement.cafemanagementbackend.table.dto.ban;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BanRequest {
    // Không bao gồm soBan ở đây khi tạo mới, vì nó sẽ được tự động tạo

    @NotNull(message = "Vị trí không được để trống")
    private String viTri; // String để nhận từ client, sau đó convert sang Enum

    @NotNull(message = "Sức chứa không được để trống")
    private Integer sucChua; // Dùng Integer cho nullability khi validation
}