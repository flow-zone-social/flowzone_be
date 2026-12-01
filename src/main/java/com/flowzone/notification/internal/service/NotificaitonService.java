package com.flowzone.notification.internal.service;

import com.flowzone.notification.internal.dto.NoticeRequest;
import com.flowzone.notification.internal.dto.NotificationDTO;
import com.flowzone.notification.internal.dto.NotificationCursorResponse;
import com.flowzone.notification.internal.dto.NotificationResponse;

public interface NotificaitonService {
    NotificationResponse createNotification(NoticeRequest notificationRequest);
    void notifcationCreateConsumer (NotificationDTO dto) ;
    NotificationCursorResponse getNotifications(String userId, String cursor);
    long getCountNotificationByRecipientId(String recipient);
    NotificationResponse readNotification(String notificationId);
}
