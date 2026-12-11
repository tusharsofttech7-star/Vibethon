package com.stark.vibeathon.repository;

import com.stark.vibeathon.entity.RestaurantSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RestaurantSettingRepository extends JpaRepository<RestaurantSetting, Long> {

    Optional<RestaurantSetting> findTopByOrderByIdAsc();
}
