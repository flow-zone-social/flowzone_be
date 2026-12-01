package com.flowzone.chat.internal.dto;

import com.flowzone.user.api.ActorSnapshotDTO;
import com.flowzone.chat.internal.dto.MessageDTO;
import com.flowzone.chat.internal.entity.Conversation;
import com.flowzone.chat.internal.enums.ConversationType;
import com.flowzone.chat.internal.enums.MemberRole;
import com.flowzone.chat.internal.enums.MessageType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConversationMemberDTO {
    String id;
    ConversationType type;
    String name;
    String conversationAvatar;
    String userId;
    String displayName;
    String avatar;
    MessageDTO lastMessage;
    double unreadCount;

    String messageId;
    String senderId;
    String content;
    MessageType messageType;
    String replyToId;
    LocalDateTime createdAt;
}
