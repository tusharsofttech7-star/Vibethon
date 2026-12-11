package com.stark.vibeathon.dto;

import com.stark.vibeathon.entity.WaitlistStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateWaitlistStatusRequest {

    @NotNull(message = "Waitlist status is required")
    private WaitlistStatus status;
}
