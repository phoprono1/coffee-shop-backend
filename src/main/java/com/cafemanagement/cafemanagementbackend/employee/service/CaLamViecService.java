package com.cafemanagement.cafemanagementbackend.employee.service;

import com.cafemanagement.cafemanagementbackend.employee.dto.ca_lam_viec.CaLamViecRequest;
import com.cafemanagement.cafemanagementbackend.employee.dto.ca_lam_viec.CaLamViecResponse;
import com.cafemanagement.cafemanagementbackend.employee.entity.CaLamViec;
import com.cafemanagement.cafemanagementbackend.employee.repository.CaLamViecRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CaLamViecService {
    private final CaLamViecRepository caLamViecRepository;

    public CaLamViecService(CaLamViecRepository caLamViecRepository) {
        this.caLamViecRepository = caLamViecRepository;
    }

    @Transactional
    public CaLamViecResponse createCaLamViec(CaLamViecRequest caLamViecRequest) {
        if (caLamViecRepository.findByTenCa(caLamViecRequest.getTenCa()).isPresent()) {
            throw new RuntimeException("Ca làm việc đã tồn tại: " + caLamViecRequest.getTenCa());
        }

        CaLamViec caLamViec = new CaLamViec();
        caLamViec.setTenCa(caLamViecRequest.getTenCa());
        caLamViec.setGioBatDau(caLamViecRequest.getGioBatDau());
        caLamViec.setGioKetThuc(caLamViecRequest.getGioKetThuc());

        CaLamViec savedCaLamViec = caLamViecRepository.save(caLamViec);
        return mapToResponse(savedCaLamViec);
    }

    public List<CaLamViecResponse> getAllCaLamViec() {
        return caLamViecRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public CaLamViecResponse getCaLamViecById(Integer id) {
        CaLamViec caLamViec = caLamViecRepository.findById(id).orElseThrow(()-> new RuntimeException("Không tìm thấy ca làm việc với ID: " + id));
        return mapToResponse(caLamViec);
    }

    @Transactional
    public CaLamViecResponse updateCaLamViec(Integer id, CaLamViecRequest caLamViecRequest) {
        CaLamViec existingCaLamViec = caLamViecRepository.findById(id).orElseThrow(()->new RuntimeException("Không tìm thấy ca làm việc với ID: " + id));

        existingCaLamViec.setTenCa(caLamViecRequest.getTenCa());
        existingCaLamViec.setGioBatDau(caLamViecRequest.getGioBatDau());
        existingCaLamViec.setGioKetThuc(caLamViecRequest.getGioKetThuc());

        CaLamViec updatedCaLamViec = caLamViecRepository.save(existingCaLamViec);

        return mapToResponse(updatedCaLamViec);
    }

    @Transactional
    public void deleteCaLamViec(Integer id) {
        if (!caLamViecRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy ca làm việc với ID: " + id);
        }
        caLamViecRepository.deleteById(id);
    }

    public CaLamViecResponse mapToResponse(CaLamViec caLamViec) {
        CaLamViecResponse caLamViecResponse = new CaLamViecResponse();
        caLamViecResponse.setId(caLamViec.getId()); 
        caLamViecResponse.setTenCa(caLamViec.getTenCa());
        caLamViecResponse.setGioBatDau(caLamViec.getGioBatDau());
        caLamViecResponse.setGioKetThuc(caLamViec.getGioKetThuc());
        return caLamViecResponse;
    }
}
