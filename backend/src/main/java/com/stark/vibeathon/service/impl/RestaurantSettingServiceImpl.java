package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.dto.RestaurantSettingRequest;
import com.stark.vibeathon.dto.RestaurantSettingResponse;
import com.stark.vibeathon.entity.RestaurantSetting;
import com.stark.vibeathon.exception.BadRequestException;
import com.stark.vibeathon.repository.RestaurantSettingRepository;
import com.stark.vibeathon.service.RestaurantSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class RestaurantSettingServiceImpl implements RestaurantSettingService {

    private final RestaurantSettingRepository restaurantSettingRepository;

    @Override
    @Transactional
    public RestaurantSetting getSettingsEntity() {
        return restaurantSettingRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> restaurantSettingRepository.save(
                        RestaurantSetting.builder()
                                .restaurantName("RestroDesk Bistro")
                                .openTime(LocalTime.of(10, 0))
                                .closeTime(LocalTime.of(23, 0))
                                .defaultDurationMinutes(90)
                                .slotIntervalMinutes(30)
                                .maxPartySize(12)
                                .autoAssignEnabled(true)
                                .build()
                ));
    }

    @Override
    @Transactional
    public RestaurantSettingResponse getSettings() {
        return DtoMapper.toSettingResponse(getSettingsEntity());
    }

    @Override
    @Transactional
    public RestaurantSettingResponse updateSettings(RestaurantSettingRequest request) {
        if (!request.getCloseTime().isAfter(request.getOpenTime())) {
            throw new BadRequestException("Closing time must be after opening time");
        }

        RestaurantSetting setting = getSettingsEntity();
        setting.setRestaurantName(request.getRestaurantName().trim());
        setting.setOpenTime(request.getOpenTime());
        setting.setCloseTime(request.getCloseTime());
        setting.setDefaultDurationMinutes(request.getDefaultDurationMinutes());
        setting.setSlotIntervalMinutes(request.getSlotIntervalMinutes());
        setting.setMaxPartySize(request.getMaxPartySize());
        setting.setAutoAssignEnabled(request.getAutoAssignEnabled());

        RestaurantSetting saved = restaurantSettingRepository.save(setting);
        return DtoMapper.toSettingResponse(saved);
    }
}
