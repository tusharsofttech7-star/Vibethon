package com.stark.vibeathon.controller;

import com.stark.vibeathon.config.AuthenticatedUser;
import com.stark.vibeathon.dto.ApiResponse;
import com.stark.vibeathon.dto.CreateStaffRequest;
import com.stark.vibeathon.dto.DiningTableRequest;
import com.stark.vibeathon.dto.DiningTableResponse;
import com.stark.vibeathon.dto.PagedResponse;
import com.stark.vibeathon.dto.UpdateStaffRoleRequest;
import com.stark.vibeathon.dto.UpdateStaffStatusRequest;
import com.stark.vibeathon.dto.UserResponse;
import com.stark.vibeathon.entity.Role;
import com.stark.vibeathon.service.StaffManagementService;
import com.stark.vibeathon.service.TableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminManagementController {

    private final TableService tableService;
    private final StaffManagementService staffManagementService;

    @GetMapping("/tables")
    public ResponseEntity<ApiResponse<List<DiningTableResponse>>> listAllTables() {
        return ResponseEntity.ok(ApiResponse.ok(tableService.getAllTablesAdmin(), "All dining tables retrieved"));
    }

    @PostMapping("/tables")
    public ResponseEntity<ApiResponse<DiningTableResponse>> addTable(@Valid @RequestBody DiningTableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(tableService.createTable(request), "Dining table created"));
    }

    @PutMapping("/tables/{id}")
    public ResponseEntity<ApiResponse<DiningTableResponse>> editTable(
            @PathVariable Long id,
            @Valid @RequestBody DiningTableRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(tableService.updateTable(id, request), "Dining table updated"));
    }

    @DeleteMapping("/tables/{id}")
    public ResponseEntity<ApiResponse<Void>> removeTable(@PathVariable Long id) {
        tableService.deleteOrRetireTable(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Dining table removed or retired"));
    }

    @GetMapping("/staff")
    public ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> listAccounts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                staffManagementService.listUsers(search, role, page, Math.min(size, 50)),
                "Accounts retrieved"
        ));
    }

    @PostMapping("/staff")
    public ResponseEntity<ApiResponse<UserResponse>> addStaffAccount(@Valid @RequestBody CreateStaffRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(staffManagementService.createStaffUser(request), "Staff account created"));
    }

    @PatchMapping("/staff/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> setAccountStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStaffStatusRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentAdmin
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                staffManagementService.updateUserActiveStatus(id, request.getActive(), currentAdmin.getUserId()),
                "Account status updated"
        ));
    }

    @PatchMapping("/staff/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> setAccountRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStaffRoleRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentAdmin
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                staffManagementService.updateUserRole(id, request.getRole(), currentAdmin.getUserId()),
                "Account role updated"
        ));
    }
}
