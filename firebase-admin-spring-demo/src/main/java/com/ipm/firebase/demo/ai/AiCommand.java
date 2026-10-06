package com.ipm.firebase.demo.ai;

import java.util.Map;

/** Comando estructurado producido por el parser (IA o reglas). */
public record AiCommand(String action, Map<String, String> params) {}
