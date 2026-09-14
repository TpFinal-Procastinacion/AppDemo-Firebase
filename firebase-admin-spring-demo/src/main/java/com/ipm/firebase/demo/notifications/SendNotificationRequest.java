package com.ipm.firebase.demo.notifications;

import java.util.Map;

public record SendNotificationRequest(
        String deviceToken,
        String title,
        String body,
        Map<String, String> data
) {}
