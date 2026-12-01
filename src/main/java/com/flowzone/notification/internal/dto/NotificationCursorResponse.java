package com.flowzone.notification.internal.dto;

import java.util.List;

public record NotificationCursorResponse(
        List<NotificationResponse> items,
        String nextCursor,
        boolean hasMore
) {
}
