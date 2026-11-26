package com.building.enums;

import com.building.exception.BadRequestException;

public enum BuildingStatus {

    CANCELLED((short) 0, "Đã hủy bỏ"),
    IN_PROGRESS((short) 1, "Đang thực hiện"),
    COMPLETED((short) 2, "Đã hoàn thành");

    private final short code;
    private final String label;

    BuildingStatus(short code, String label) {
        this.code = code;
        this.label = label;
    }

    public short getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static BuildingStatus fromCode(Short code) {
        if (code == null) {
            throw new BadRequestException("Trạng thái không được để trống");
        }
        for (BuildingStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new BadRequestException("Trạng thái không hợp lệ (chỉ chấp nhận 0: Đã hủy bỏ, 1: Đang thực hiện, 2: Đã hoàn thành)");
    }
}
