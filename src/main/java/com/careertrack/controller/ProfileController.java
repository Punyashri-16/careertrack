package com.careertrack.controller;

import com.careertrack.dto.ProfileUpdateRequest;
import com.careertrack.entity.User;
import com.careertrack.exception.DuplicateResourceException;
import com.careertrack.security.CustomUserDetails;
import com.careertrack.security.SecurityUtils;
import com.careertrack.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final SecurityUtils securityUtils;

    public ProfileController(UserService userService, SecurityUtils securityUtils) {
        this.userService = userService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public String profilePage(Model model) {
        Long userId = securityUtils.getCurrentUserId();
        User user = userService.findById(userId);

        ProfileUpdateRequest dto = new ProfileUpdateRequest();
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setCollege(user.getCollege());
        dto.setDegreeBranch(user.getDegreeBranch());
        dto.setGraduationYear(user.getGraduationYear());
        dto.setBio(user.getBio());

        model.addAttribute("profileRequest", dto);
        model.addAttribute("user", user);
        model.addAttribute("activePage", "profile");
        return "profile/index";
    }

    @PostMapping
    public String updateProfile(@Valid @ModelAttribute("profileRequest") ProfileUpdateRequest profileRequest,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Long userId = securityUtils.getCurrentUserId();
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userService.findById(userId));
            model.addAttribute("activePage", "profile");
            return "profile/index";
        }
        try {
            User updated = userService.updateProfile(userId, profileRequest);
            refreshSecurityPrincipal(updated);
        } catch (DuplicateResourceException ex) {
            bindingResult.rejectValue("email", "duplicate.email", ex.getMessage());
            model.addAttribute("user", userService.findById(userId));
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("activePage", "profile");
            return "profile/index";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/profile";
    }

    private void refreshSecurityPrincipal(User updated) {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        if (current != null) {
            CustomUserDetails updatedDetails = new CustomUserDetails(updated);
            UsernamePasswordAuthenticationToken newAuth = new UsernamePasswordAuthenticationToken(
                    updatedDetails, current.getCredentials(), updatedDetails.getAuthorities());
            newAuth.setDetails(current.getDetails());
            SecurityContextHolder.getContext().setAuthentication(newAuth);
        }
    }
}
