package com.bank_project.auth;

import com.bank_project.user.UserRole;

public record CurrentUserResponse(
        String username,
        UserRole role
) {}