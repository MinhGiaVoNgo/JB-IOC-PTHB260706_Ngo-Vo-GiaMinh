package com.building.service;

import com.building.dto.request.BuildingRequest;
import com.building.dto.response.BuildingResponse;
import com.building.dto.response.PageResponse;

public interface BuildingService {

    PageResponse<BuildingResponse> getAllBuildings(int page, int size);

    BuildingResponse getBuildingById(Long id);

    BuildingResponse createBuilding(BuildingRequest request);

    BuildingResponse updateBuilding(Long id, BuildingRequest request);

    BuildingResponse updateBuildingStatus(Long id, Short newStatus);

    PageResponse<BuildingResponse> searchBuildings(String name, Short status, int page, int size);
}
