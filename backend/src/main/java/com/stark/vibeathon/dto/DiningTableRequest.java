package com.stark.vibeathon.dto;

import com.stark.vibeathon.entity.TableShape;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DiningTableRequest {

    @NotBlank(message = "Table number is required")
    @Size(max = 20, message = "Table number must not exceed 20 characters")
    private String tableNumber;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 30, message = "Capacity must not exceed 30")
    private Integer capacity;

    @NotBlank(message = "Zone is required")
    @Size(max = 60, message = "Zone must not exceed 60 characters")
    private String zone;

    @NotNull(message = "Floor X coordinate is required")
    @Min(1)
    @Max(12)
    private Integer posX;

    @NotNull(message = "Floor Y coordinate is required")
    @Min(1)
    @Max(12)
    private Integer posY;

    @NotNull(message = "Table shape is required")
    private TableShape shape;

    private Boolean active = Boolean.TRUE;
}
