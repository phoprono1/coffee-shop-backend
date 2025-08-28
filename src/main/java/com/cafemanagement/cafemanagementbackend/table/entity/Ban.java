package com.cafemanagement.cafemanagementbackend.table.entity;

import com.cafemanagement.cafemanagementbackend.table.enums.TrangThaiBan;
import com.cafemanagement.cafemanagementbackend.table.enums.ViTri;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ban")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ban {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "so_ban", unique = true)
    private String soBan;

    @Enumerated(EnumType.STRING)
    @Column(name = "vi_tri",  nullable = false)
    private ViTri viTri;

    @Column(name = "suc_chua", nullable = false)
    private int sucChua;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai_ban", nullable = false)
    private TrangThaiBan trangThaiBan;
}
