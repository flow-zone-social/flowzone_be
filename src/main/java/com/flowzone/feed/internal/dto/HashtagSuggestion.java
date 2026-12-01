package com.flowzone.feed.internal.dto;

import lombok.*;

@Builder
public record HashtagSuggestion(
        String id,
        String name,
        int usageCount
) {
}
