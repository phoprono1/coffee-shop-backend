package com.cafemanagement.cafemanagementbackend.employee.repository;

import com.cafemanagement.cafemanagementbackend.employee.entity.CaLamViec;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CaLamViecRepository extends JpaRepository<CaLamViec,Integer> {
    Optional<CaLamViec> findByTenCa(String tenCa);
}
