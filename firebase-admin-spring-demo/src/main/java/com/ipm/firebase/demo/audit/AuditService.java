package com.ipm.firebase.demo.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Auditoría de acciones administrativas (en memoria, últimas 500) + log.
 * Pendiente: persistir en Firestore (colección audit_logs).
 */
@Service
public class AuditService {
    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);
    private static final int MAX = 500;
    private final LinkedList<Map<String, Object>> entries = new LinkedList<>();

    public synchronized void record(String actorUid, String prompt, String action,
                                    Map<String, ?> params, boolean dryRun, String outcome) {
        Map<String, Object> e = Map.of(
                "timestamp", Instant.now().toString(),
                "actorUid", String.valueOf(actorUid),
                "prompt", String.valueOf(prompt),
                "action", String.valueOf(action),
                "params", params == null ? Map.of() : params,
                "dryRun", dryRun,
                "outcome", String.valueOf(outcome)
        );
        entries.addFirst(e);
        if (entries.size() > MAX) entries.removeLast();
        logger.info("AUDIT {}", e);
    }

    public synchronized List<Map<String, Object>> latest(int limit) {
        return Collections.unmodifiableList(new ArrayList<>(entries.subList(0, Math.min(limit, entries.size()))));
    }
}
