package com.onework.meeting_room_demo.controller;

import com.onework.meeting_room_demo.dto.UserSummaryDto;
import com.onework.meeting_room_demo.dto.UserUpdateRequest;
import com.onework.meeting_room_demo.entity.User;
import com.onework.meeting_room_demo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.onework.meeting_room_demo.dto.UserSummaryDto;
import java.util.List;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ✅ NEW: List users for dropdown
    // GET /api/users
    @GetMapping
    public List<UserSummaryDto> list() {
        return userService.listUsers();
    }

    // Get user profile
    @GetMapping("/{id}")
    public User get(@PathVariable Long id) {
        return userService.getUser(id);
    }

    // Update user profile (jobNumber + phone)
    @PatchMapping("/{id}")
    public User patch(@PathVariable Long id, @RequestBody UserUpdateRequest req) {
        return userService.updateUser(id, req);
    }

    @ExceptionHandler({IllegalArgumentException.class})
    public ResponseEntity<?> handle(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
