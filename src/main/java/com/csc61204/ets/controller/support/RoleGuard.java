package com.csc61204.ets.controller.support;

import com.csc61204.ets.model.User;
import com.csc61204.ets.model.UserRole;


/** Utility checks that the signed-in user holds the required role. */

public final class RoleGuard {

    private RoleGuard() {
    }

    public static boolean hasRole(User user, UserRole role) {
        return user != null && user.getRole() == role;
    }
}
