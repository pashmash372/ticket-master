package com.ticketmaster.user.service;

import com.ticketmaster.common.error.BusinessException;
import com.ticketmaster.user.dto.UpdateUserRequest;
import com.ticketmaster.user.dto.UserResponse;
import com.ticketmaster.user.entity.User;
import com.ticketmaster.user.entity.UserRole;
import com.ticketmaster.user.entity.UserStatus;
import com.ticketmaster.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;

    public UserResponse getById(UUID id) {
        return userRepo.findById(id).map(UserResponse::from)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", HttpStatus.NOT_FOUND));
    }

    public Page<UserResponse> list(int page, int size) {
        return userRepo.findAll(PageRequest.of(page, size)).map(UserResponse::from);
    }

    @Transactional
    public UserResponse updateRoleOrStatus(UUID id, UpdateUserRequest req) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", HttpStatus.NOT_FOUND));
        if (req.role() != null) {
            try { u.setRole(UserRole.valueOf(req.role())); }
            catch (IllegalArgumentException e) {
                throw new BusinessException("INVALID_ROLE", "Invalid role: " + req.role(), HttpStatus.BAD_REQUEST);
            }
        }
        if (req.status() != null) {
            try { u.setStatus(UserStatus.valueOf(req.status())); }
            catch (IllegalArgumentException e) {
                throw new BusinessException("INVALID_STATUS", "Invalid status: " + req.status(), HttpStatus.BAD_REQUEST);
            }
        }
        return UserResponse.from(userRepo.save(u));
    }
}