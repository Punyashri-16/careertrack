package com.careertrack.service.impl;

import com.careertrack.dto.ProfileUpdateRequest;
import com.careertrack.dto.RegisterRequest;
import com.careertrack.entity.Role;
import com.careertrack.entity.User;
import com.careertrack.exception.DuplicateResourceException;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.ActivityLogService;
import com.careertrack.service.UserService;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl extends BaseUserOwnedService implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           ActivityLogService activityLogService) {
        super(userRepository);
        this.passwordEncoder = passwordEncoder;
        this.activityLogService = activityLogService;
    }

    @Override
    @Transactional
    public User registerStudent(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email address already exists.");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setCollege(trimToNull(request.getCollege()));
        user.setDegreeBranch(trimToNull(request.getDegreeBranch()));
        user.setGraduationYear(request.getGraduationYear());
        user.setRole(Role.ROLE_STUDENT);

        User saved = userRepository.save(user);
        activityLogService.log(saved, "Account", "Registered", "Created CareerTrack student account");
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long userId) {
        return requireUser(userId);
    }

    @Override
    @Transactional
    public User updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = requireUser(userId);
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, userId)) {
            throw new DuplicateResourceException("Another account already uses this email address.");
        }

        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setCollege(trimToNull(request.getCollege()));
        user.setDegreeBranch(trimToNull(request.getDegreeBranch()));
        user.setGraduationYear(request.getGraduationYear());
        user.setBio(trimToNull(request.getBio()));

        User updated = userRepository.save(user);
        activityLogService.log(updated, "Profile", "Updated", "Updated student profile information");
        return updated;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
