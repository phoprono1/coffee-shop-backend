package com.cafemanagement.cafemanagementbackend.employee.entity;

import com.cafemanagement.cafemanagementbackend.employee.enums.TrangThaiLichLamViec;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "lich_lam_viec", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"id_nhan_vien", "ngay", "id_ca_lam_viec"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LichLamViec {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nhan_vien", nullable = false)
    private NhanVien nhanVien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ca_lam_viec", nullable = false)
    private CaLamViec caLamViec;

    @Column(name = "ngay", nullable = false)
    private LocalDate ngay;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThaiLichLamViec trangThaiLichLamViec;

    @Column(name = "ghi_chu", nullable = true)
    private String ghiChu;

    @OneToMany(mappedBy = "lichLamViec", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ChamCong> chamCongs;
}
