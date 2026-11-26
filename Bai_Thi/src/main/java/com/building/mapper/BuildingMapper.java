package com.building.mapper;

import com.building.dto.request.BuildingRequest;
import com.building.dto.response.BuildingResponse;
import com.building.entity.Building;
import com.building.enums.BuildingStatus;
import org.springframework.stereotype.Component;

@Component
public class BuildingMapper {

    public Building toEntity(BuildingRequest request, String designPath) {
        Building building = new Building();
        building.setBuildingName(request.getBuildingName().trim());
        building.setBuildingArea(request.getBuildingArea());
        building.setAreaUnit(request.getAreaUnit().trim());
        building.setStartDate(request.getStartDate());
        building.setTime(request.getTime());
        building.setTimeUnit(request.getTimeUnit().trim());
        building.setDesign(designPath);
        building.setContent(request.getContent().trim());
        building.setStatus(request.getStatus() != null ? request.getStatus() : BuildingStatus.IN_PROGRESS.getCode());
        return building;
    }

    public void updateEntity(Building building, BuildingRequest request) {
        building.setBuildingName(request.getBuildingName().trim());
        building.setBuildingArea(request.getBuildingArea());
        building.setAreaUnit(request.getAreaUnit().trim());
        building.setStartDate(request.getStartDate());
        building.setTime(request.getTime());
        building.setTimeUnit(request.getTimeUnit().trim());
        building.setContent(request.getContent().trim());
    }

    public BuildingResponse toResponse(Building building) {
        BuildingResponse response = new BuildingResponse();
        response.setId(building.getId());
        response.setBuildingName(building.getBuildingName());
        response.setBuildingArea(building.getBuildingArea());
        response.setAreaUnit(building.getAreaUnit());
        response.setStartDate(building.getStartDate());
        response.setTime(building.getTime());
        response.setTimeUnit(building.getTimeUnit());
        response.setDesign(building.getDesign());
        response.setContent(building.getContent());
        response.setStatus(building.getStatus());
        response.setStatusLabel(BuildingStatus.fromCode(building.getStatus()).getLabel());
        return response;
    }
}
