package com.cafemanagement.cafemanagementbackend.security;

import com.cafemanagement.cafemanagementbackend.employee.entity.NhanVien;
import com.cafemanagement.cafemanagementbackend.employee.repository.NhanVienRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class NhanVienUserDetailsService implements UserDetailsService {
    private final NhanVienRepository nhanVienRepository;

    public NhanVienUserDetailsService(NhanVienRepository nhanVienRepository) {
        this.nhanVienRepository = nhanVienRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        NhanVien nhanVien = nhanVienRepository.findByEmail(email)
                .orElseThrow(()-> new UsernameNotFoundException("Không tìm thấy nhân viên với email: " + email));

        return User.builder()
                .username(nhanVien.getEmail())
                .password(nhanVien.getMatKhau())
                .roles(nhanVien.getChucVu().name())
                .build();
    }
}
