package com.cafemanagement.cafemanagementbackend.menu.controller;

import com.cafemanagement.cafemanagementbackend.menu.dto.cong_thuc.CongThucRequest;
import com.cafemanagement.cafemanagementbackend.menu.dto.cong_thuc.CongThucResponse;
import com.cafemanagement.cafemanagementbackend.menu.service.CongThucService;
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
@RequestMapping("api/v1/cong-thuc")
@Tag(name = "Quản lý công thức", description = "API quản lý thông tin công thức")
public class CongThucController {
    private final CongThucService congThucService;

    public CongThucController(CongThucService congThucService) {
        this.congThucService = congThucService;
    }

    @Operation(summary = "Tạo công thức mới")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo công thức mới thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
    })
    @PostMapping()
    public ResponseEntity<CongThucResponse> createCongThuc(@Valid @RequestBody CongThucRequest congThucRequest) {
        CongThucResponse congThucResponse = congThucService.createCongThuc(congThucRequest);
        return new ResponseEntity<>(congThucResponse, HttpStatus.CREATED);
    }

    @Operation(summary = "Lấy danh sách tất cả các công thức")
    @GetMapping
    public ResponseEntity<List<CongThucResponse>> getAllCongThuc() {
        List<CongThucResponse> congThucResponses = congThucService.getAllCongThuc();
        return ResponseEntity.ok(congThucResponses);
    }

    @Operation(summary = "Lấy thông tin công thức theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm thấy công thức"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy công thức")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CongThucResponse> getCongThucById(@PathVariable Long id) {
        CongThucResponse congThucResponse = congThucService.getCongThucById(id);
        return ResponseEntity.ok(congThucResponse);
    }

    @Operation(summary = "Cập nhật thông tin công thức theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật cng thức thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy công thức")
    })
    @PutMapping("/{id}")
    public ResponseEntity<CongThucResponse> updateCongThuc(@PathVariable Long id, @Valid @RequestBody CongThucRequest congThucRequest) {
        CongThucResponse congThucResponse = congThucService.updateCongThuc(id, congThucRequest);
        return ResponseEntity.ok(congThucResponse);
    }

    @Operation(summary = "Xóa công thức theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa công thức thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy công thức")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<CongThucResponse> deleteCongThuc(@PathVariable Long id) {
        congThucService.deleteCongThuc(id);
        return ResponseEntity.noContent().build();
    }
}
