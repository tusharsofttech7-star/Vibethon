package com.stark.vibeathon.service;

import com.stark.vibeathon.dto.RestaurantSettingRequest;
import com.stark.vibeathon.dto.RestaurantSettingResponse;
import com.stark.vibeathon.entity.RestaurantSetting;

public interface RestaurantSettingService {

    RestaurantSetting getSettingsEntity();

    RestaurantSettingResponse getSettings();

    RestaurantSettingResponse updateSettings(RestaurantSettingRequest request);
}
