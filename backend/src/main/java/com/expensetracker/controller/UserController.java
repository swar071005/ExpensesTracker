
package com.expensetracker.controller;

import com.expensetracker.dto.UserProfileResponse;
import com.expensetracker.entity.User;
import com.expensetracker.service.UserService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get Logged-in User Profile
    @GetMapping("/profile")
    public UserProfileResponse getProfile(Authentication authentication) {

        User user = userService.getUserByEmail(
                authentication.getName()
        );

        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}
