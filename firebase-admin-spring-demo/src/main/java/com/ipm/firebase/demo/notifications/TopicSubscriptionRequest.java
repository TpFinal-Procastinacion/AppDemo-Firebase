package com.ipm.firebase.demo.notifications;

public record TopicSubscriptionRequest(
        String deviceToken,
        String topic
) {}
