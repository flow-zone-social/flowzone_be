package com.flowzone.comment.internal.service;

import com.flowzone.comment.internal.dto.LikeReplyCommentDTO;
import com.flowzone.comment.internal.dto.ReplyCommentRequest;
import com.flowzone.comment.internal.dto.ReplyCommentResponse;
import com.flowzone.comment.internal.dto.ReplyCommentUpdateDTORequest;

import java.util.List;

public interface ReplyCommentService {

    ReplyCommentResponse addReplyComment(ReplyCommentRequest request);

    ReplyCommentResponse updateReplyComment(ReplyCommentUpdateDTORequest request);

    String deleteReplyComment(String replyCommentId);

    // Methods from timelineService
    List<ReplyCommentResponse> getReplyCommentsByCommentId(String commentId);

    // Method for like reply comment
    boolean likeReplyComment(LikeReplyCommentDTO request);
}
