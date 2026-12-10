package com.javabuilder.backendservice.service;

import com.javabuilder.backendservice.dto.response.UserProfileInfo;

import java.util.List;

public interface UserService {
    UserProfileInfo getUserProfileInfo();

    List<UserProfileInfo> getAllUsers();
}
