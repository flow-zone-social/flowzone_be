package com.flowzone.notification.internal.service;

import com.flowzone.notification.internal.dto.NotificationGroupResponse;
import com.flowzone.notification.api.NotificationType;

import java.util.List;

public interface DemoNotificationService {
//    NotificationResponse create(DemoNotificationRequest request);
    List<NotificationGroupResponse> getByRecipient(String recipientId, NotificationType type, int page);
}
