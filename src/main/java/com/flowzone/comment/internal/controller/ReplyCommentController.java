package com.flowzone.comment.internal.controller;

import com.flowzone.shared.response.ApiResponse;
import com.flowzone.comment.internal.dto.LikeReplyCommentDTO;
import com.flowzone.comment.internal.dto.ReplyCommentRequest;
import com.flowzone.comment.internal.dto.ReplyCommentResponse;
import com.flowzone.comment.internal.dto.ReplyCommentUpdateDTORequest;
import com.flowzone.comment.internal.service.ReplyCommentService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/comment/reply")
public class ReplyCommentController {

    ReplyCommentService replyCommentService;

    @PostMapping("/like")
    public ApiResponse<Map<String, Boolean>> likeReplyComment(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid LikeReplyCommentDTO request
    ) {
        request.setUserId(jwt.getSubject());
        boolean like = replyCommentService.likeReplyComment(request);
        Map<String, Boolean> map = new HashMap<>();
        map.put("like", like);
        return ApiResponse.<Map<String, Boolean>>builder()
                .data(map)
                .dateTime(LocalDateTime.now())
                .message(like ? "Reply comment liked successfully" : "Reply comment unliked successfully")
                .build();
    }

    @PostMapping
    public ApiResponse<ReplyCommentResponse> replyComment(
            @AuthenticationPrincipal Jwt jwt,
            ReplyCommentRequest request
    ) {
        request.setUserId(jwt.getSubject());
        return ApiResponse.<ReplyCommentResponse>builder()
                .data(replyCommentService.addReplyComment(request))
                .dateTime(LocalDateTime.now())
                .message("Reply comment created successfully")
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteReplyComment(@PathVariable("id") String id) {
        return ApiResponse.<String>builder()
                .data(replyCommentService.deleteReplyComment(id))
                .message("Delete reply comment successfully")
                .build();
    }

    @PutMapping
    public ApiResponse<ReplyCommentResponse> updateReplyComment(
            @AuthenticationPrincipal Jwt jwt,
            ReplyCommentUpdateDTORequest request
    ) {
        request.setUserId(jwt.getSubject());
        return ApiResponse.<ReplyCommentResponse>builder()
                .data(replyCommentService.updateReplyComment(request))
                .message("Update reply comment successfully")
                .build();
    }

    // API from timelineService
    @GetMapping
    public ApiResponse<List<ReplyCommentResponse>> getReplyCommentByCommentId(@RequestParam("comment_id") String commentId) {
        return ApiResponse.<List<ReplyCommentResponse>>builder()
                .data(replyCommentService.getReplyCommentsByCommentId(commentId))
                .dateTime(LocalDateTime.now())
                .statusCode(200)
                .message("Reply comment retrieved successfully")
                .build();
    }
}
