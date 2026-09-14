package com.ipm.firebase.demo.auth;

import java.util.Map;

public record VerifyTokenResponse(
        boolean valid,
        String uid,
        String email,
        long expiresAtSeconds,
        Map<String, Object> claims
) {
}
