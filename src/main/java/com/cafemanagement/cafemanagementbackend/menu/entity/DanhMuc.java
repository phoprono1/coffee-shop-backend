package com.cafemanagement.cafemanagementbackend.menu.entity; // Đặt trong module menu

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "danh_muc")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DanhMuc {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_danh_muc", nullable = false, unique = true) // Tên danh mục nên là duy nhất
    private String tenDanhMuc;

    @Column(name = "mo_ta") // Mô tả có thể null
    private String moTa;

    // Có thể thêm trường vị trí hiển thị (order) nếu muốn sắp xếp danh mục trên POS
    // @Column(name = "thu_tu_hien_thi")
    // private Integer thuTuHienThi;

    // Có thể thêm mối quan hệ OneToMany tới ThucDon nếu bạn cần truy cập ngược lại
    // @OneToMany(mappedBy = "danhMuc", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    // @ToString.Exclude
    // private List<ThucDon> thucDons;
}