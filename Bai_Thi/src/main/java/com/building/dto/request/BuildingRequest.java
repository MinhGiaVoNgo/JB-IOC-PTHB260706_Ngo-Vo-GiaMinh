package com.building.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

public class BuildingRequest {

    @NotBlank(message = "Tên tòa nhà không được để trống")
    @Size(max = 100, message = "Tên tòa nhà tối đa 100 ký tự")
    private String buildingName;

    @NotNull(message = "Diện tích xây dựng không được để trống")
    @Positive(message = "Diện tích xây dựng phải lớn hơn 0")
    private Double buildingArea;

    @NotBlank(message = "Đơn vị diện tích xây dựng không được để trống")
    @Size(max = 10, message = "Đơn vị diện tích xây dựng tối đa 10 ký tự")
    private String areaUnit;

    @NotNull(message = "Ngày khởi công không được để trống")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "Thời gian xây dựng không được để trống")
    @Positive(message = "Thời gian xây dựng phải lớn hơn 0")
    private Integer time;

    @NotBlank(message = "Đơn vị tính thời gian xây dựng không được để trống")
    @Size(max = 10, message = "Đơn vị tính thời gian xây dựng tối đa 10 ký tự")
    private String timeUnit;

    @Size(max = 255, message = "Đường dẫn hình ảnh tối đa 255 ký tự")
    private String design;

    @JsonIgnore
    private MultipartFile designFile;

    @NotBlank(message = "Nội dung xây dựng không được để trống")
    @Size(max = 255, message = "Nội dung xây dựng tối đa 255 ký tự")
    private String content;

    @Min(value = 0, message = "Trạng thái chỉ chấp nhận: 0 (Đã hủy bỏ), 1 (Đang thực hiện), 2 (Đã hoàn thành)")
    @Max(value = 2, message = "Trạng thái chỉ chấp nhận: 0 (Đã hủy bỏ), 1 (Đang thực hiện), 2 (Đã hoàn thành)")
    private Short status;

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public Double getBuildingArea() {
        return buildingArea;
    }

    public void setBuildingArea(Double buildingArea) {
        this.buildingArea = buildingArea;
    }

    public String getAreaUnit() {
        return areaUnit;
    }

    public void setAreaUnit(String areaUnit) {
        this.areaUnit = areaUnit;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public Integer getTime() {
        return time;
    }

    public void setTime(Integer time) {
        this.time = time;
    }

    public String getTimeUnit() {
        return timeUnit;
    }

    public void setTimeUnit(String timeUnit) {
        this.timeUnit = timeUnit;
    }

    public String getDesign() {
        return design;
    }

    public void setDesign(String design) {
        this.design = design;
    }

    public MultipartFile getDesignFile() {
        return designFile;
    }

    public void setDesignFile(MultipartFile designFile) {
        this.designFile = designFile;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Short getStatus() {
        return status;
    }

    public void setStatus(Short status) {
        this.status = status;
    }
}
