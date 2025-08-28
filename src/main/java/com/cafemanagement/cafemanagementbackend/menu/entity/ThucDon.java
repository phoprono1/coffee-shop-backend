package com.cafemanagement.cafemanagementbackend.menu.entity;

// import com.cafemanagement.cafemanagementbackend.menu.enums.LoaiMon; // <-- XÓA DÒNG NÀY
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL; // Giữ nguyên nếu dùng @URL

import java.math.BigDecimal;

@Entity
@Table(name = "thuc_don")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ThucDon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_mon", nullable = false, unique = true) // Tên món nên là duy nhất
    private String tenMon;

    @Column(name = "mo_ta", nullable = true)
    private String moTa;

    @Column(name = "gia", nullable = false)
    private BigDecimal gia;

    // Thay thế LoaiMon bằng quan hệ ManyToOne với DanhMuc
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_danh_muc", nullable = false) // Một món phải thuộc về một danh mục
    private DanhMuc danhMuc; // <-- THAY ĐỔI QUAN TRỌNG NHẤT

    @URL // Đảm bảo @URL vẫn hoạt động hoặc bạn tự validation URL trong service
    @Column(name = "url_hinh_anh", nullable = false)
    private String urlHinhAnh;

    @Column(name = "kha_dung", nullable = false) // khaDung không thể null
    private boolean khaDung;

    // Nếu bạn có mối quan hệ OneToMany với CongThuc (để lấy công thức của món), hãy thêm vào đây
    // @OneToMany(mappedBy = "thucDon", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    // @ToString.Exclude
    // private List<CongThuc> congThucs;
}