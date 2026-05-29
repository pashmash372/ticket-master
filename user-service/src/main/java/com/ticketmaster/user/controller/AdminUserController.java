package com.ticketmaster.user.controller;

import com.ticketmaster.user.dto.UpdateUserRequest;
import com.ticketmaster.user.dto.UserResponse;
import com.ticketmaster.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<Page<UserResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(userService.list(page, size));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<UserResponse> updateRoleOrStatus(
            @PathVariable UUID id, @RequestBody UpdateUserRequest req) {
        return ResponseEntity.ok(userService.updateRoleOrStatus(id, req));
    }
}