package com.flowzone.feed.internal.mapper;

import com.flowzone.feed.internal.dto.HashtagDTO;
import com.flowzone.feed.internal.dto.HashtagRequest;
import com.flowzone.feed.internal.entity.Hashtag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface HashtagMapper {

    HashtagDTO toDTO(Hashtag hashtag);

    List<HashtagDTO> toListDTO(List<Hashtag> hashtags);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usageCount", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Hashtag toEntity(HashtagRequest request);
}
