package com.building.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BuildingStatusRequest {

    @NotNull(message = "Trạng thái không được để trống")
    @Min(value = 0, message = "Trạng thái chỉ chấp nhận: 0 (Đã hủy bỏ), 1 (Đang thực hiện), 2 (Đã hoàn thành)")
    @Max(value = 2, message = "Trạng thái chỉ chấp nhận: 0 (Đã hủy bỏ), 1 (Đang thực hiện), 2 (Đã hoàn thành)")
    private Short status;

    public BuildingStatusRequest() {
    }

    public BuildingStatusRequest(Short status) {
        this.status = status;
    }

    public Short getStatus() {
        return status;
    }

    public void setStatus(Short status) {
        this.status = status;
    }
}
