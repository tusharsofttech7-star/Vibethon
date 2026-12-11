package com.stark.vibeathon.controller;

import com.stark.vibeathon.dto.ApiResponse;
import com.stark.vibeathon.dto.RestaurantSettingResponse;
import com.stark.vibeathon.service.RestaurantSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/restaurant")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantSettingService restaurantSettingService;

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<RestaurantSettingResponse>> getSettings() {
        return ResponseEntity.ok(ApiResponse.ok(restaurantSettingService.getSettings(), "Restaurant settings retrieved"));
    }
}
