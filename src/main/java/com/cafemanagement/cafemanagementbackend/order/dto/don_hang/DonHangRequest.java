package com.cafemanagement.cafemanagementbackend.order.dto.don_hang;

import com.cafemanagement.cafemanagementbackend.order.dto.chi_tiet_don_hang.ChiTietDonHangRequest; // Sẽ tạo sau
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class DonHangRequest {
    // Có thể null nếu khách chưa chọn bàn hoặc là đơn take-away
    private Long banId;

    // ID nhân viên tạo đơn hàng. Sẽ lấy từ JWT của người đang đăng nhập.
    // Vì vậy, không cần @NotNull ở đây, service sẽ tự lấy.
    private Long nhanVienId;

    // Danh sách các chi tiết đơn hàng (các món trong đơn)
    @Valid // Quan trọng: Áp dụng validation cho các đối tượng lồng nhau
    @NotEmpty(message = "Đơn hàng phải có ít nhất một món")
    private List<ChiTietDonHangRequest> chiTietDonHangs;

    // Thêm trường khuyenMaiId (có thể null nếu không áp dụng khuyến mãi)
    private Long khuyenMaiId;

    // Không cần thông tin về tổng tiền hay trạng thái từ request, service sẽ tính toán và gán.
    // Không cần thời gian tạo/cập nhật, service sẽ tự gán LocalDateTime.now().
}