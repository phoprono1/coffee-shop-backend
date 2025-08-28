package com.cafemanagement.cafemanagementbackend.menu.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "cong_thuc")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CongThuc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_thuc_don", nullable = false)
    private ThucDon thucDon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nguyen_vat_lieu", nullable = false)
    private NguyenVatLieu nguyenVatLieu;

    @Column(name = "so_luong_su_dung", nullable = false)
    private BigDecimal soLuongSuDung;
}
