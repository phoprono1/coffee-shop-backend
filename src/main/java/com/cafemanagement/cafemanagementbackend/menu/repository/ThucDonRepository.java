package com.cafemanagement.cafemanagementbackend.menu.repository;

import com.cafemanagement.cafemanagementbackend.menu.entity.ThucDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ThucDonRepository extends JpaRepository<ThucDon, Long> {
    Optional<ThucDon> findByTenMon(String tenMon);
}
