package com.ipm.firebase.demo.auth;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.stereotype.Service;

@Service
public class TokenVerifierService {

    public VerifyTokenResponse verify(String idToken) throws FirebaseAuthException {
        FirebaseToken decoded = FirebaseAuth.getInstance().verifyIdToken(idToken);
        long expiresAtSeconds = 0L;
        Object expClaim = decoded.getClaims().get("exp");
        if (expClaim instanceof Number expAsNumber) {
            expiresAtSeconds = expAsNumber.longValue();
        }

        return new VerifyTokenResponse(
                true,
                decoded.getUid(),
                decoded.getEmail(),
                expiresAtSeconds,
                decoded.getClaims()
        );
    }
}
