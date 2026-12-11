package com.stark.vibeathon.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Getter
@Component
public class RateLimitProperties {

    private final boolean enabled;
    private final long authCapacity;
    private final long authRefillMinutes;
    private final long apiCapacity;
    private final long apiRefillMinutes;

    public RateLimitProperties(
            @Value("${app.rate-limit.enabled:true}") boolean enabled,
            @Value("${app.rate-limit.auth-capacity:30}") long authCapacity,
            @Value("${app.rate-limit.auth-refill-minutes:1}") long authRefillMinutes,
            @Value("${app.rate-limit.api-capacity:180}") long apiCapacity,
            @Value("${app.rate-limit.api-refill-minutes:1}") long apiRefillMinutes
    ) {
        this.enabled = enabled;
        this.authCapacity = authCapacity;
        this.authRefillMinutes = authRefillMinutes;
        this.apiCapacity = apiCapacity;
        this.apiRefillMinutes = apiRefillMinutes;
    }
}
