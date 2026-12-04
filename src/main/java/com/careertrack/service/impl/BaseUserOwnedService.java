package com.careertrack.service.impl;

import com.careertrack.entity.User;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.repository.UserRepository;

/**
 * Abstract base class providing shared student lookup for user-owned domain services.
 */
public abstract class BaseUserOwnedService {

    protected final UserRepository userRepository;

    protected BaseUserOwnedService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    protected User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student account not found."));
    }
}
