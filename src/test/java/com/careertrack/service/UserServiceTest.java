package com.careertrack.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.careertrack.dto.RegisterRequest;
import com.careertrack.entity.User;
import com.careertrack.exception.DuplicateResourceException;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ActivityLogService activityLogService;

    private PasswordEncoder passwordEncoder;
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserServiceImpl(userRepository, passwordEncoder, activityLogService);
    }

    @Test
    void registerStudent_hashesPasswordAndNormalizesEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("  Rohan Verma  ");
        req.setEmail("Rohan.Verma@College.EDU");
        req.setPassword("secret123");
        req.setConfirmPassword("secret123");
        req.setCollege("NIT");
        req.setGraduationYear(2027);

        when(userRepository.existsByEmailIgnoreCase("rohan.verma@college.edu")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        User saved = userService.registerStudent(req);

        assertThat(saved.getFullName()).isEqualTo("Rohan Verma");
        assertThat(saved.getEmail()).isEqualTo("rohan.verma@college.edu");
        assertThat(saved.getPasswordHash()).isNotEqualTo("secret123");
        assertThat(passwordEncoder.matches("secret123", saved.getPasswordHash())).isTrue();
        verify(activityLogService).log(eq(saved), eq("Account"), eq("Registered"), any(String.class));
    }

    @Test
    void registerStudent_throwsOnDuplicateEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Rohan");
        req.setEmail("duplicate@college.edu");
        req.setPassword("secret123");
        req.setConfirmPassword("secret123");

        when(userRepository.existsByEmailIgnoreCase("duplicate@college.edu")).thenReturn(true);

        assertThatThrownBy(() -> userService.registerStudent(req))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }
}
