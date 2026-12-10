package com.javabuilder.backendservice.controller;

import com.javabuilder.backendservice.dto.response.ApiResponse;
import com.javabuilder.backendservice.dto.response.UserProfileInfo;
import com.javabuilder.backendservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    @GetMapping("/myInfo")
    public ApiResponse<UserProfileInfo> getUserInfo() {
        var data = userService.getUserProfileInfo();
        return ApiResponse.<UserProfileInfo>builder()
                .status("success")
                .message("Get user information success")
                .data(data)
                .build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping
    public ApiResponse<List<UserProfileInfo>> getAllUsers() {
        var data = userService.getAllUsers();
        return ApiResponse.<List<UserProfileInfo>>builder()
                .status("success")
                .message("Get All Users success")
                .data(data)
                .build();
    }
}
