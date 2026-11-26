package com.building.service.impl;

import com.building.dto.request.BuildingRequest;
import com.building.dto.response.BuildingResponse;
import com.building.dto.response.PageResponse;
import com.building.entity.Building;
import com.building.enums.BuildingStatus;
import com.building.exception.BadRequestException;
import com.building.exception.DuplicateResourceException;
import com.building.exception.ResourceNotFoundException;
import com.building.mapper.BuildingMapper;
import com.building.repository.BuildingRepository;
import com.building.service.BuildingService;
import com.building.service.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BuildingServiceImpl implements BuildingService {

    private static final int DEFAULT_PAGE_SIZE = 5;

    private final BuildingRepository buildingRepository;
    private final FileStorageService fileStorageService;
    private final BuildingMapper buildingMapper;

    public BuildingServiceImpl(
            BuildingRepository buildingRepository,
            FileStorageService fileStorageService,
            BuildingMapper buildingMapper) {
        this.buildingRepository = buildingRepository;
        this.fileStorageService = fileStorageService;
        this.buildingMapper = buildingMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BuildingResponse> getAllBuildings(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        Page<BuildingResponse> mappedPage = buildingRepository.findAll(pageable)
                .map(buildingMapper::toResponse);
        return new PageResponse<>(mappedPage);
    }

    @Override
    @Transactional(readOnly = true)
    public BuildingResponse getBuildingById(Long id) {
        Building building = findBuildingEntityById(id);
        return buildingMapper.toResponse(building);
    }

    @Override
    @Transactional
    public BuildingResponse createBuilding(BuildingRequest request) {
        String trimmedName = request.getBuildingName().trim();
        if (buildingRepository.existsByBuildingNameIgnoreCase(trimmedName)) {
            throw new DuplicateResourceException("buildingName", "Tên tòa nhà đã tồn tại: " + trimmedName);
        }

        if (request.getStatus() != null) {
            BuildingStatus.fromCode(request.getStatus());
        }

        String designPath = resolveDesignForCreate(request);
        Building building = buildingMapper.toEntity(request, designPath);
        Building saved = buildingRepository.save(building);
        return buildingMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BuildingResponse updateBuilding(Long id, BuildingRequest request) {
        Building building = findBuildingEntityById(id);

        String trimmedName = request.getBuildingName().trim();
        if (buildingRepository.existsByBuildingNameIgnoreCaseAndIdNot(trimmedName, id)) {
            throw new DuplicateResourceException("buildingName", "Tên tòa nhà đã tồn tại ở bản ghi khác: " + trimmedName);
        }

        if (request.getStatus() != null) {
            BuildingStatus requestedStatus = BuildingStatus.fromCode(request.getStatus());
            if (building.getStatus() == BuildingStatus.COMPLETED.getCode()
                    && requestedStatus != BuildingStatus.COMPLETED) {
                throw new BadRequestException("Tòa nhà đã hoàn thành (status = 2), không thể thay đổi trạng thái");
            }
            building.setStatus(requestedStatus.getCode());
        }

        String oldDesignPath = building.getDesign();
        if (request.getDesignFile() != null && !request.getDesignFile().isEmpty()) {
            String uploadedPath = fileStorageService.storeImage(request.getDesignFile());
            building.setDesign(uploadedPath);
            fileStorageService.deleteIfLocalUpload(oldDesignPath);
        } else if (request.getDesign() != null && !request.getDesign().isBlank()) {
            building.setDesign(request.getDesign().trim());
        }

        buildingMapper.updateEntity(building, request);
        Building updated = buildingRepository.save(building);
        return buildingMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public BuildingResponse updateBuildingStatus(Long id, Short newStatus) {
        BuildingStatus targetStatus = BuildingStatus.fromCode(newStatus);
        Building building = findBuildingEntityById(id);

        if (building.getStatus() == BuildingStatus.COMPLETED.getCode()) {
            throw new BadRequestException("Tòa nhà đã hoàn thành (status = 2), không được phép thay đổi trạng thái nữa");
        }

        building.setStatus(targetStatus.getCode());
        Building updated = buildingRepository.save(building);
        return buildingMapper.toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BuildingResponse> searchBuildings(String name, Short status, int page, int size) {
        if (status != null) {
            BuildingStatus.fromCode(status);
        }

        Pageable pageable = buildPageable(page, size);
        boolean hasName = name != null && !name.isBlank();
        boolean hasStatus = status != null;

        Page<Building> result;
        if (hasName && hasStatus) {
            result = buildingRepository.findByBuildingNameContainingIgnoreCaseAndStatus(name.trim(), status, pageable);
        } else if (hasName) {
            result = buildingRepository.findByBuildingNameContainingIgnoreCase(name.trim(), pageable);
        } else if (hasStatus) {
            result = buildingRepository.findByStatus(status, pageable);
        } else {
            result = buildingRepository.findAll(pageable);
        }

        return new PageResponse<>(result.map(buildingMapper::toResponse));
    }

    private Building findBuildingEntityById(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tòa nhà với mã ID: " + id));
    }

    private Pageable buildPageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size > 0 ? size : DEFAULT_PAGE_SIZE;
        return PageRequest.of(safePage, safeSize, Sort.by("id").ascending());
    }

    private String resolveDesignForCreate(BuildingRequest request) {
        if (request.getDesignFile() != null && !request.getDesignFile().isEmpty()) {
            return fileStorageService.storeImage(request.getDesignFile());
        }
        if (request.getDesign() != null && !request.getDesign().isBlank()) {
            return request.getDesign().trim();
        }
        throw new BadRequestException("Đường dẫn hoặc tệp hình ảnh bản thiết kế (design / designFile) không được để trống");
    }
}
