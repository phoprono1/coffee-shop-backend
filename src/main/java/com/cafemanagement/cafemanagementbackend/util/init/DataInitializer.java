package com.cafemanagement.cafemanagementbackend.util.init;

import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.enums.ChucVu;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final NhanVienRepository nhanVienRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(NhanVienRepository nhanVienRepository, PasswordEncoder passwordEncoder) {
        this.nhanVienRepository = nhanVienRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void run(String... args) throws Exception {
        // Kiểm tra xem đã có quản lý chưa
        if (nhanVienRepository.findByEmail("ronhoangdn1970@gmail.com").isEmpty()) {
            NhanVien admin = new NhanVien();
            admin.setTen("Hoàng Phố");
            admin.setEmail("ronhoangdn1970@gmail.com");
            admin.setSdt("0935649878");
            admin.setChucVu(ChucVu.QUAN_LY);
            admin.setNgayVaoLam(LocalDate.now());
            admin.setLuongCoBan(new BigDecimal("50000"));
            admin.setMatKhau(passwordEncoder.encode("hoangpho"));

            nhanVienRepository.save(admin);
            log.info("Đã tạo tài khoản quản lý mặc định: ronhoangdn1970@gmail.com / hoangpho");
        } else {
            log.info("Tài khoản quản lý mặc định đã tồn tại");
        }
    }
}
