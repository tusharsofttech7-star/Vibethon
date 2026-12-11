package com.stark.vibeathon.dto;

import com.stark.vibeathon.entity.TableStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DiningTableStatusRequest {

    @NotNull(message = "Table status is required")
    private TableStatus status;
}
