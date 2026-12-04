package com.careertrack.service;

import com.careertrack.dto.ProfileUpdateRequest;
import com.careertrack.dto.RegisterRequest;
import com.careertrack.entity.User;

public interface UserService {

    User registerStudent(RegisterRequest request);

    User findById(Long userId);

    User updateProfile(Long userId, ProfileUpdateRequest request);
}
