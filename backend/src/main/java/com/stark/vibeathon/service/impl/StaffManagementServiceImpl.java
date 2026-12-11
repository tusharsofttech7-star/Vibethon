package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.dto.CreateStaffRequest;
import com.stark.vibeathon.dto.PagedResponse;
import com.stark.vibeathon.dto.UserResponse;
import com.stark.vibeathon.entity.Role;
import com.stark.vibeathon.entity.User;
import com.stark.vibeathon.exception.BadRequestException;
import com.stark.vibeathon.exception.ConflictException;
import com.stark.vibeathon.exception.ResourceNotFoundException;
import com.stark.vibeathon.repository.RefreshTokenRepository;
import com.stark.vibeathon.repository.UserRepository;
import com.stark.vibeathon.service.StaffManagementService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StaffManagementServiceImpl implements StaffManagementService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> listUsers(String search, Role role, int page, int size) {
        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.notEqual(root.get("role"), Role.CUSTOMER));

            if (role != null) {
                if (role == Role.MANAGER) {
                    predicates.add(root.get("role").in(Role.MANAGER, Role.ADMIN));
                } else if (role == Role.WAITER) {
                    predicates.add(root.get("role").in(Role.WAITER, Role.STAFF));
                } else {
                    predicates.add(cb.equal(root.get("role"), role));
                }
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Page<User> users = userRepository.findAll(
                spec,
                PageRequest.of(page, size, Sort.by(Sort.Order.asc("role"), Sort.Order.asc("fullName")))
        );
        return PagedResponse.from(users, DtoMapper::toUserResponse);
    }

    @Override
    @Transactional
    public UserResponse createStaffUser(CreateStaffRequest request) {
        if (!request.getRole().isEmployee()) {
            throw new BadRequestException("Only WAITER or MANAGER employee roles are allowed");
        }
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An employee account with email " + normalizedEmail + " already exists");
        }

        User employee = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .phone(request.getPhone() != null ? request.getPhone().trim() : null)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .active(true)
                .build();

        return DtoMapper.toUserResponse(userRepository.save(employee));
    }

    @Override
    @Transactional
    public UserResponse updateUserActiveStatus(Long userId, boolean active, Long currentAdminId) {
        if (userId.equals(currentAdminId) && !active) {
            throw new BadRequestException("You cannot deactivate your own manager account");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee account not found"));

        user.setActive(active);
        if (!active) {
            refreshTokenRepository.revokeAllUserTokens(user.getId());
        }
        return DtoMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long userId, Role role, Long currentAdminId) {
        if (!role.isEmployee()) {
            throw new BadRequestException("Only WAITER or MANAGER employee roles are allowed");
        }
        if (userId.equals(currentAdminId) && !role.isManager()) {
            throw new BadRequestException("You cannot demote your own manager account");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee account not found"));

        user.setRole(role);
        return DtoMapper.toUserResponse(userRepository.save(user));
    }
}
