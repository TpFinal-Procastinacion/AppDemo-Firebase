package com.ipm.firebase.demo.admin;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminRoleService {

    /**
     * Asigna el custom claim 'admin: true' a un usuario
     * @param uid ID del usuario al que se le asignará rol admin
     * @return Map con resultado de la operación
     */
    public Map<String, Object> setAdminRole(String uid) throws FirebaseAuthException {
        UserRecord user = FirebaseAuth.getInstance().getUser(uid);
        
        Map<String, Object> customClaims = new HashMap<>();
        if (user.getCustomClaims() != null) {
            customClaims.putAll(user.getCustomClaims());
        }
        customClaims.put("admin", true);

        FirebaseAuth.getInstance().setCustomUserClaims(uid, customClaims);

        return Map.of(
                "success", true,
                "message", "Usuario " + user.getEmail() + " ahora es admin",
                "uid", uid
        );
    }

    /**
     * Remueve el rol admin de un usuario
     * @param uid ID del usuario
     * @return Map con resultado de la operación
     */
    public Map<String, Object> removeAdminRole(String uid) throws FirebaseAuthException {
        UserRecord user = FirebaseAuth.getInstance().getUser(uid);
        
        Map<String, Object> customClaims = new HashMap<>();
        if (user.getCustomClaims() != null) {
            customClaims.putAll(user.getCustomClaims());
        }
        customClaims.remove("admin");

        FirebaseAuth.getInstance().setCustomUserClaims(uid, customClaims);

        return Map.of(
                "success", true,
                "message", "Rol admin removido de " + user.getEmail(),
                "uid", uid
        );
    }

    /**
     * Verifica si un token contiene el custom claim 'admin: true'
     * @param claims Map de claims del token decodificado
     * @return true si el usuario es admin
     */
    public boolean isAdmin(Map<String, Object> claims) {
        Object adminClaim = claims.get("admin");
        return adminClaim instanceof Boolean && (Boolean) adminClaim;
    }
}
