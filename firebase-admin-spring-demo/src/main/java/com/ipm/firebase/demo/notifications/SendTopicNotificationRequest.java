package com.ipm.firebase.demo.notifications;

import java.util.Map;

public record SendTopicNotificationRequest(
        String topic,
        String title,
        String body,
        Map<String, String> data
) {}
