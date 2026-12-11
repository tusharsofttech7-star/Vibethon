package com.stark.vibeathon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssignWaitlistTableRequest {

    private Long tableId;

    private boolean seatImmediately = true;
}
