package com.ahaancollection.security;

import com.ahaancollection.entity.Role;
import com.ahaancollection.exception.ApiException;
import org.springframework.http.HttpStatus;

public final class CustomerAccessGuard {

    private CustomerAccessGuard() {}

    public static void requireCustomer(UserPrincipal principal) {
        if (principal == null) return;
        Role role = principal.getRole();
        if (role != null && role != Role.CUSTOMER) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "You are signed in as " + formatRoleLabel(role) + " (" + role.name()
                            + "). Customer access is not available for admin accounts. Please use the Dashboard or sign in with a customer account."
            );
        }
    }

    public static String formatRoleLabel(Role role) {
        if (role == null) return "Staff";
        return switch (role) {
            case OWNER -> "Owner";
            case CATALOGUE_MANAGER -> "Catalogue Manager";
            case ORDER_STAFF -> "Order Staff";
            case MARKETING_MANAGER -> "Marketing Manager";
            case CUSTOMER -> "Customer";
        };
    }
}
