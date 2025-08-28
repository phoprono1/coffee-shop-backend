package com.cafemanagement.cafemanagementbackend.employee.controller;

import com.cafemanagement.cafemanagementbackend.employee.dto.ca_lam_viec.CaLamViecRequest;
import com.cafemanagement.cafemanagementbackend.employee.dto.ca_lam_viec.CaLamViecResponse;
import com.cafemanagement.cafemanagementbackend.employee.service.CaLamViecService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ca-lam-viec")
@Tag(name = "Quản lý ca làm việc", description = "API quản lý thông tin ca làm việc")
public class CaLamViecController {

    private final CaLamViecService caLamViecService;

    public CaLamViecController(CaLamViecService caLamViecService) {
        this.caLamViecService = caLamViecService;
    }

    @Operation(summary = "Tạo mới một ca làm việc")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo ca làm việc thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    })
    @PostMapping
    public ResponseEntity<CaLamViecResponse> createCaLamViec(@Valid @RequestBody CaLamViecRequest caLamViecRequest) {
        CaLamViecResponse caLamViecResponse = caLamViecService.createCaLamViec(caLamViecRequest);
        return new ResponseEntity<>(caLamViecResponse, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả ca làm việc")
    @GetMapping
    public ResponseEntity<List<CaLamViecResponse>> getAllCaLamViec() {
        List<CaLamViecResponse> caLamViecResponses = caLamViecService.getAllCaLamViec();
        return ResponseEntity.ok(caLamViecResponses);
    }

    @Operation(summary = "Lấy thông tin ca làm việc theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy ca làm việc"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy ca làm việc")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CaLamViecResponse> getCaLamViecById(@PathVariable Integer id) {
        CaLamViecResponse caLamViecResponse = caLamViecService.getCaLamViecById(id);
        return ResponseEntity.ok(caLamViecResponse);
    }

    @Operation(summary = "Cập nhật thông tin ca làm việc theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật ca làm việc thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy ca làm việc")
    })
    @PutMapping("/{id}")
    public ResponseEntity<CaLamViecResponse> updateCaLamViec(@PathVariable Integer id, @Valid @RequestBody CaLamViecRequest caLamViecRequest) {
        CaLamViecResponse caLamViecResponse = caLamViecService.updateCaLamViec(id, caLamViecRequest);
        return ResponseEntity.ok(caLamViecResponse);
    }

    @Operation(summary = "Xóa ca làm việc theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa ca làm việc thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy ca làm việc")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<CaLamViecResponse> deleteCaLamViec(@PathVariable Integer id) {
        caLamViecService.deleteCaLamViec(id);
        return ResponseEntity.noContent().build();
    }
}
