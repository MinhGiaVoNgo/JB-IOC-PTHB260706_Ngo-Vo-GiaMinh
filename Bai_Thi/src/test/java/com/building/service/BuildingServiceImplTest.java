package com.building.service;

import com.building.dto.request.BuildingRequest;
import com.building.dto.response.BuildingResponse;
import com.building.entity.Building;
import com.building.exception.BadRequestException;
import com.building.exception.DuplicateResourceException;
import com.building.mapper.BuildingMapper;
import com.building.repository.BuildingRepository;
import com.building.service.impl.BuildingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuildingServiceImplTest {

    @Mock
    private BuildingRepository buildingRepository;

    @Mock
    private FileStorageService fileStorageService;

    private BuildingServiceImpl buildingService;

    @BeforeEach
    void setUp() {
        buildingService = new BuildingServiceImpl(buildingRepository, fileStorageService, new BuildingMapper());
    }

    @Test
    void createBuilding_ShouldDefaultStatusToOne_WhenStatusIsNull() {
        BuildingRequest request = sampleRequest("Landmark 81");
        when(buildingRepository.existsByBuildingNameIgnoreCase("Landmark 81")).thenReturn(false);
        when(buildingRepository.save(any(Building.class))).thenAnswer(inv -> {
            Building b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });

        BuildingResponse response = buildingService.createBuilding(request);

        assertEquals(1L, response.getId());
        assertEquals((short) 1, response.getStatus());
        assertEquals("Đang thực hiện", response.getStatusLabel());
    }

    @Test
    void createBuilding_ShouldThrowDuplicate_WhenNameExists() {
        BuildingRequest request = sampleRequest("Landmark 81");
        when(buildingRepository.existsByBuildingNameIgnoreCase("Landmark 81")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> buildingService.createBuilding(request));
        verify(buildingRepository, never()).save(any());
    }

    @Test
    void updateBuildingStatus_ShouldReject_WhenCurrentStatusIsCompleted() {
        Building completedBuilding = new Building();
        completedBuilding.setId(1L);
        completedBuilding.setBuildingName("Landmark 81");
        completedBuilding.setStatus((short) 2);

        when(buildingRepository.findById(1L)).thenReturn(Optional.of(completedBuilding));

        assertThrows(BadRequestException.class, () -> buildingService.updateBuildingStatus(1L, (short) 1));
        verify(buildingRepository, never()).save(any());
    }

    private BuildingRequest sampleRequest(String name) {
        BuildingRequest req = new BuildingRequest();
        req.setBuildingName(name);
        req.setBuildingArea(12000.5);
        req.setAreaUnit("m2");
        req.setStartDate(LocalDate.of(2026, 1, 15));
        req.setTime(24);
        req.setTimeUnit("thang");
        req.setDesign("/uploads/sample.png");
        req.setContent("Xay dung khu phuc hop thuong mai");
        return req;
    }
}
