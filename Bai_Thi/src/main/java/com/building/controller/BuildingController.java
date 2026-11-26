package com.building.controller;

import com.building.dto.request.BuildingRequest;
import com.building.dto.request.BuildingStatusRequest;
import com.building.dto.response.ApiResponse;
import com.building.dto.response.BuildingResponse;
import com.building.dto.response.PageResponse;
import com.building.service.BuildingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/buildings")
public class BuildingController {

    private final BuildingService buildingService;

    public BuildingController(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    // 1. Lấy danh sách tất cả tòa nhà (phân trang mặc định 5 item/trang)
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BuildingResponse>>> getAllBuildings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        PageResponse<BuildingResponse> data = buildingService.getAllBuildings(page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách tòa nhà thành công", data, HttpStatus.OK));
    }

    // Xem chi tiết 1 tòa nhà theo mã ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BuildingResponse>> getBuildingById(@PathVariable Long id) {
        BuildingResponse data = buildingService.getBuildingById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin tòa nhà thành công", data, HttpStatus.OK));
    }

    // 2A. Thêm mới tòa nhà (multipart/form-data - hỗ trợ upload ảnh qua designFile hoặc file)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BuildingResponse>> createBuildingMultipart(
            @Valid @ModelAttribute BuildingRequest request,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        attachFallbackFile(request, file);
        BuildingResponse created = buildingService.createBuilding(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm mới tòa nhà thành công", created, HttpStatus.CREATED));
    }

    // 2B. Thêm mới tòa nhà (application/json)
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<BuildingResponse>> createBuildingJson(
            @Valid @RequestBody BuildingRequest request) {
        BuildingResponse created = buildingService.createBuilding(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm mới tòa nhà thành công", created, HttpStatus.CREATED));
    }

    // 3A. Cập nhật thông tin tòa nhà theo ID (multipart/form-data - có xử lý upload ảnh)
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BuildingResponse>> updateBuildingMultipart(
            @PathVariable Long id,
            @Valid @ModelAttribute BuildingRequest request,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        attachFallbackFile(request, file);
        BuildingResponse updated = buildingService.updateBuilding(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin tòa nhà thành công", updated, HttpStatus.OK));
    }

    // 3B. Cập nhật thông tin tòa nhà theo ID (application/json)
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<BuildingResponse>> updateBuildingJson(
            @PathVariable Long id,
            @Valid @RequestBody BuildingRequest request) {
        BuildingResponse updated = buildingService.updateBuilding(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin tòa nhà thành công", updated, HttpStatus.OK));
    }

    // 4. Thay đổi trạng thái xây dựng tòa nhà (hỗ trợ cả PATCH và PUT, truyền JSON hoặc query param)
    @RequestMapping(value = "/{id}/status", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public ResponseEntity<ApiResponse<BuildingResponse>> updateBuildingStatus(
            @PathVariable Long id,
            @RequestParam(name = "status", required = false) Short statusParam,
            @RequestBody(required = false) BuildingStatusRequest request) {
        Short newStatus = statusParam != null ? statusParam : (request != null ? request.getStatus() : null);
        BuildingResponse updated = buildingService.updateBuildingStatus(id, newStatus);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái tòa nhà thành công", updated, HttpStatus.OK));
    }

    // 5. Tìm kiếm tòa nhà theo tên (tương đối) và/hoặc trạng thái (chính xác)
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<BuildingResponse>>> searchBuildings(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String buildingName,
            @RequestParam(required = false) Short status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        String keyword = (name != null && !name.isBlank()) ? name : buildingName;
        PageResponse<BuildingResponse> data = buildingService.searchBuildings(keyword, status, page, size);
        return ResponseEntity.ok(ApiResponse.success("Tìm kiếm tòa nhà thành công", data, HttpStatus.OK));
    }

    private void attachFallbackFile(BuildingRequest request, MultipartFile file) {
        if ((request.getDesignFile() == null || request.getDesignFile().isEmpty()) && file != null && !file.isEmpty()) {
            request.setDesignFile(file);
        }
    }
}
