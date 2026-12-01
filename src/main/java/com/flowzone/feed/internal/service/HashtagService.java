package com.flowzone.feed.internal.service;

import com.flowzone.feed.internal.dto.HashtagDTO;
import com.flowzone.feed.internal.dto.HashtagRequest;
import com.flowzone.feed.internal.dto.HashtagSuggestion;

import java.util.List;

public interface HashtagService {
    List<HashtagSuggestion> findHastagByName(String name);

    List<HashtagDTO> getAllHashtags();

    HashtagDTO getHashtagById(String id);

    HashtagDTO createHashtag(HashtagRequest request);

    HashtagDTO updateHashtag(String id, HashtagRequest request);

    void deleteHashtag(String id);

    HashtagDTO restoreHashtag(String id);

    void useHashtag(String hashtagName, String postId);
}
