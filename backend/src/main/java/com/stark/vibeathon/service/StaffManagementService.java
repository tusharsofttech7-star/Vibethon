package com.stark.vibeathon.service;

import com.stark.vibeathon.dto.CreateStaffRequest;
import com.stark.vibeathon.dto.PagedResponse;
import com.stark.vibeathon.dto.UserResponse;
import com.stark.vibeathon.entity.Role;

public interface StaffManagementService {

    PagedResponse<UserResponse> listUsers(String search, Role role, int page, int size);

    UserResponse createStaffUser(CreateStaffRequest request);

    UserResponse updateUserActiveStatus(Long userId, boolean active, Long currentAdminId);

    UserResponse updateUserRole(Long userId, Role role, Long currentAdminId);
}
