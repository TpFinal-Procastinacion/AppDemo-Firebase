package com.ipm.firebase.demo.ai;

import java.util.Optional;

/**
 * Traduce lenguaje natural a un AiCommand. Implementación actual: reglas.
 * Para usar un LLM, crear otra implementación que devuelva JSON validado;
 * el AiCommandService igual aplica la allowlist.
 */
public interface IntentParser {
    Optional<AiCommand> parse(String prompt);
}
