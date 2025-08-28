package com.cafemanagement.cafemanagementbackend.order.entity;

import com.cafemanagement.cafemanagementbackend.menu.entity.ThucDon;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "chi_tiet_don_hang")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChiTietDonHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_don_hang", nullable = false)
    private DonHang donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_thuc_don", nullable = false)
    private ThucDon thucDon;

    @Column(name = "so_luong", nullable = false)
    private int soLuong;

    @Column(name = "gia_ban_tai_thoi_diem", nullable = false)
    private BigDecimal giaBanTaiThoiDiem;

    @Column(name = "ghi_chu_tuy_chinh", nullable = true)
    private String ghiChuTuyChinh;

}
