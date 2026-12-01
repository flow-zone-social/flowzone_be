package com.flowzone.comment.internal.service;

import com.flowzone.comment.internal.dto.CommentDTORequest;
import com.flowzone.comment.internal.dto.CommentResponse;
import com.flowzone.comment.internal.dto.CommentUpdateDTORequest;
import com.flowzone.comment.internal.entity.Comment;

import java.util.List;

public interface CommentService {
    CommentResponse addComment(CommentDTORequest comment);

    boolean toggleLikeComment(String commentId, String userId);

    Integer countLike(String commentId, String userId);

    CommentResponse updateComment(CommentUpdateDTORequest comment);

    String deleteComment(String commentID);

    // Methods from timelineService
    List<CommentResponse> getComments(String postId);

    CommentResponse convertToCommentResponse(Comment comment);
}
