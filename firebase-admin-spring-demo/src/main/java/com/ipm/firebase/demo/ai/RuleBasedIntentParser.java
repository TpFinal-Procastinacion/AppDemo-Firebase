package com.ipm.firebase.demo.ai;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class RuleBasedIntentParser implements IntentParser {

    private static final Pattern SET_ADMIN =
            Pattern.compile("(?i)(?:promov\\w*|hac\\w*\\s+admin|dar\\s+admin|set[_ ]admin).*?uid\\s*[=:]?\\s*([A-Za-z0-9]{6,128})");
    private static final Pattern REMOVE_ADMIN =
            Pattern.compile("(?i)(?:quit\\w*|remov\\w*|revoc\\w*|remove[_ ]admin).*?uid\\s*[=:]?\\s*([A-Za-z0-9]{6,128})");
    private static final Pattern TOPIC =
            Pattern.compile("(?i)(?:envi\\w*|manda\\w*).*?topic\\s*[=:]?\\s*([A-Za-z0-9_.~%-]{1,900})\\s+t[ií]tulo\\s*[=:]?\\s*\"([^\"]+)\"\\s+(?:mensaje|body)\\s*[=:]?\\s*\"([^\"]+)\"");

    @Override
    public Optional<AiCommand> parse(String prompt) {
        if (prompt == null) return Optional.empty();
        Matcher m = REMOVE_ADMIN.matcher(prompt);
        if (m.find()) return Optional.of(new AiCommand("REMOVE_ADMIN", Map.of("uid", m.group(1))));
        m = SET_ADMIN.matcher(prompt);
        if (m.find()) return Optional.of(new AiCommand("SET_ADMIN", Map.of("uid", m.group(1))));
        m = TOPIC.matcher(prompt);
        if (m.find()) {
            return Optional.of(new AiCommand("SEND_TOPIC_NOTIFICATION",
                    Map.of("topic", m.group(1), "title", m.group(2), "body", m.group(3))));
        }
        return Optional.empty();
    }
}
