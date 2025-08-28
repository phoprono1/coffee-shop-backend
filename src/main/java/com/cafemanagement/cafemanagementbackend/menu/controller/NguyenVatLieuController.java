package com.cafemanagement.cafemanagementbackend.menu.controller;

import com.cafemanagement.cafemanagementbackend.menu.dto.nguyen_vat_lieu.NguyenVatLieuRequest;
import com.cafemanagement.cafemanagementbackend.menu.dto.nguyen_vat_lieu.NguyenVatLieuResponse;
import com.cafemanagement.cafemanagementbackend.menu.service.NguyenVatLieuService;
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
@RequestMapping("api/v1/nguyen-vat-lieu")
@Tag(name = "Quản lý nguyên vật liệu", description = "API quản lý thông tin nguyên vật liệu")
public class NguyenVatLieuController {
    private final NguyenVatLieuService nguyenVatLieuService;

    public NguyenVatLieuController(NguyenVatLieuService nguyenVatLieuService) {
        this.nguyenVatLieuService = nguyenVatLieuService;
    }

    @Operation(summary = "Tạo nguyên vật liệu mới")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo nguyên vật liệu mới thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
    })
    @PostMapping()
    public ResponseEntity<NguyenVatLieuResponse> createNguyenVatLieu(@Valid @RequestBody NguyenVatLieuRequest nguyenVatLieuRequest) {
        NguyenVatLieuResponse nguyenVatLieuResponse = nguyenVatLieuService.createNguyenVatLieu(nguyenVatLieuRequest);
        return new ResponseEntity<>(nguyenVatLieuResponse, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả các nguyên vật liệu")
    @GetMapping
    public ResponseEntity<List<NguyenVatLieuResponse>> getAllNguyenVatLieu() {
        List<NguyenVatLieuResponse> nguyenVatLieuResponses = nguyenVatLieuService.getAllNguyenVatLieu();
        return ResponseEntity.ok(nguyenVatLieuResponses);
    }

    @Operation(summary = "Lấy thông tin nguyên vật liệu theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy nguyên vật liệu"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nguyên vật liệu")
    })
    @GetMapping("/{id}")
    public ResponseEntity<NguyenVatLieuResponse> getNguyenVatLieuById(@PathVariable Long id) {
        NguyenVatLieuResponse nguyenVatLieuResponse = nguyenVatLieuService.getNguyenVatLieuById(id);
        return ResponseEntity.ok(nguyenVatLieuResponse);
    }

    @Operation(summary = "Cập nhật thông tin nguyên vật liệu theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật nguyên vật liệu thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nguyên vật liệu")
    })
    @PutMapping("/{id}")
    public ResponseEntity<NguyenVatLieuResponse> updateNguyenVatLieu(@PathVariable Long id, @Valid @RequestBody NguyenVatLieuRequest nguyenVatLieuRequest) {
        NguyenVatLieuResponse nguyenVatLieuResponse = nguyenVatLieuService.updateNguyenVatLieu(id, nguyenVatLieuRequest);
        return ResponseEntity.ok(nguyenVatLieuResponse);
    }

    @Operation(summary = "Xóa nguyên vật liệu theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa nguyên vật liệu thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy nguyên vật liệu")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<NguyenVatLieuResponse> deleteNguyenVatLieu(@PathVariable Long id) {
        nguyenVatLieuService.deleteNguyenVatLieu(id);
        return ResponseEntity.noContent().build();
    }
}
