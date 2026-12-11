package com.stark.vibeathon.dto;

import com.stark.vibeathon.entity.TableShape;
import com.stark.vibeathon.entity.TableStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiningTableResponse {

    private Long id;
    private String tableNumber;
    private int capacity;
    private String zone;
    private int posX;
    private int posY;
    private TableShape shape;
    private TableStatus status;
    private boolean active;
    private Boolean availableForSlot;
    private Boolean recommended;
}
