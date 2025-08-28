package com.cafemanagement.cafemanagementbackend.employee.controller;

import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienRequest;
import com.cafemanagement.cafemanagementbackend.employee.dto.nhan_vien.NhanVienResponse;
import com.cafemanagement.cafemanagementbackend.employee.service.NhanVienService;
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
@RequestMapping("api/v1/nhan-vien")
@Tag(name = "Quản lý nhân viên", description = "API quản lý thông tin nhân viên")
public class NhanVienController {

    private final NhanVienService nhanVienService;

    public NhanVienController(NhanVienService nhanVienService) {
        this.nhanVienService = nhanVienService;
    }

    @Operation(summary = "Tạo mới một nhân viên")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo nhân viên thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    })
    @PostMapping
    public ResponseEntity<NhanVienResponse> createNhanVien(@Valid @RequestBody NhanVienRequest nhanVienRequest) {
        NhanVienResponse nhanVienResponse = nhanVienService.createNhanVien(nhanVienRequest);
        return new ResponseEntity<>(nhanVienResponse, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả nhân viên")
    @GetMapping
    public ResponseEntity<List<NhanVienResponse>> getAllNhanVien() {
        List<NhanVienResponse> nhanVienResponses = nhanVienService.getAllNhanVien();
        return ResponseEntity.ok(nhanVienResponses);
    }

    @Operation(summary = "Lấy thông tin nhân viên theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy nhân viên"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nhân viên")
    })
    @GetMapping("/{id}")
    public ResponseEntity<NhanVienResponse> getNhanVienById(@PathVariable Long id) {
        NhanVienResponse nhanVienResponse = nhanVienService.getNhanVienById(id);
        return ResponseEntity.ok(nhanVienResponse);
    }

    @Operation(summary = "Cập nhật thông tin nhân viên theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật nhân viên thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nhân viên")
    })
    @PutMapping("/{id}")
    public ResponseEntity<NhanVienResponse> updateNhanVien(@PathVariable Long id, @Valid @RequestBody NhanVienRequest nhanVienRequest) {
        NhanVienResponse nhanVienResponse = nhanVienService.updateNhanVien(id, nhanVienRequest);
        return ResponseEntity.ok(nhanVienResponse);
    }

    @Operation(summary = "Xóa nhân viên theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa nhân viên thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nhân viên")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNhanVien(@PathVariable Long id) {
        nhanVienService.deleteNhanVien(id);
        return ResponseEntity.noContent().build();
    }
}
