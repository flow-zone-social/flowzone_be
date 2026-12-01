package com.flowzone.feed.api;

import com.flowzone.post.internal.dto.PostResponse;

import java.util.List;

public interface FeedApi {

    // TODO(modulith): tra ve DTO PostResponse thuoc post/internal — feed dung du lieu post
    // de build feed nen phu thuoc hai chieu post <-> feed (tach PostResponse ra post/api o buoc sau).
    List<PostResponse> buildPersonalizedFeed(String userId, int feedSize);
}
