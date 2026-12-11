package com.stark.vibeathon.dto;

import com.stark.vibeathon.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStaffRoleRequest {

    @NotNull(message = "Role is required")
    private Role role;
}
