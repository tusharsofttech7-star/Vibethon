package com.stark.vibeathon.controller;

import com.stark.vibeathon.dto.ApiResponse;
import com.stark.vibeathon.dto.RestaurantSettingRequest;
import com.stark.vibeathon.dto.RestaurantSettingResponse;
import com.stark.vibeathon.service.RestaurantSettingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/settings")
@RequiredArgsConstructor
public class AdminSettingsController {

    private final RestaurantSettingService restaurantSettingService;

    @PutMapping
    public ResponseEntity<ApiResponse<RestaurantSettingResponse>> updateSettings(
            @Valid @RequestBody RestaurantSettingRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                restaurantSettingService.updateSettings(request),
                "Restaurant settings updated"
        ));
    }
}
