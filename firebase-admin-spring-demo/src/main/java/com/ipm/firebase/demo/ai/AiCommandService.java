package com.ipm.firebase.demo.ai;

import com.google.firebase.auth.FirebaseAuthException;
import com.ipm.firebase.demo.admin.AdminRoleService;
import com.ipm.firebase.demo.audit.AuditService;
import com.ipm.firebase.demo.notifications.NotificationService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class AiCommandService {

    /** Allowlist cerrada: nada fuera de esta lista se ejecuta. */
    private static final Set<String> ALLOWED = Set.of("SET_ADMIN", "REMOVE_ADMIN", "SEND_TOPIC_NOTIFICATION");

    private final IntentParser parser;
    private final AdminRoleService roles;
    private final NotificationService notifications;
    private final AuditService audit;

    public AiCommandService(IntentParser parser, AdminRoleService roles,
                            NotificationService notifications, AuditService audit) {
        this.parser = parser;
        this.roles = roles;
        this.notifications = notifications;
        this.audit = audit;
    }

    public Map<String, Object> handle(String actorUid, String prompt, boolean dryRun, String actorSelfUid)
            throws FirebaseAuthException {
        Map<String, Object> out = new LinkedHashMap<>();
        Optional<AiCommand> parsed = parser.parse(prompt);

        if (parsed.isEmpty() || !ALLOWED.contains(parsed.get().action())) {
            audit.record(actorUid, prompt, "UNKNOWN", null, dryRun, "REJECTED");
            out.put("status", "rejected");
            out.put("message", "No entendí o no está permitido. Comandos: SET_ADMIN, REMOVE_ADMIN, SEND_TOPIC_NOTIFICATION. "
                    + "Ej: \"promové uid=abc123xyz\" o \"enviá topic=news título=\\\"Hola\\\" mensaje=\\\"Texto\\\"\"");
            return out;
        }

        AiCommand cmd = parsed.get();
        out.put("action", cmd.action());
        out.put("params", cmd.params());
        out.put("dryRun", dryRun);

        if ("REMOVE_ADMIN".equals(cmd.action()) && cmd.params().get("uid").equals(actorSelfUid)) {
            audit.record(actorUid, prompt, cmd.action(), cmd.params(), dryRun, "REJECTED_SELF");
            out.put("status", "rejected");
            out.put("message", "No podés quitarte el rol admin a vos mismo.");
            return out;
        }

        if (dryRun) {
            audit.record(actorUid, prompt, cmd.action(), cmd.params(), true, "PLANNED");
            out.put("status", "planned");
            out.put("message", "Vista previa. Reenviá con dryRun=false para ejecutar.");
            return out;
        }

        Map<String, Object> result = switch (cmd.action()) {
            case "SET_ADMIN" -> roles.setAdminRole(cmd.params().get("uid"));
            case "REMOVE_ADMIN" -> roles.removeAdminRole(cmd.params().get("uid"));
            default -> notifications.sendNotificationToTopic(
                    cmd.params().get("topic"), cmd.params().get("title"), cmd.params().get("body"), null);
        };
        audit.record(actorUid, prompt, cmd.action(), cmd.params(), false, String.valueOf(result.get("success")));
        out.put("status", "executed");
        out.put("result", result);
        return out;
    }
}
