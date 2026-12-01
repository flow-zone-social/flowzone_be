package com.flowzone.notification.internal.dto;

import com.flowzone.notification.api.NotificationType;

public record NotificationDTO(
         String recipientId,

         String senderId,

         NotificationType type
){}
