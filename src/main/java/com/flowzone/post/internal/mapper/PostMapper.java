package com.flowzone.post.internal.mapper;

import com.flowzone.post.api.ContentDTO;
import com.flowzone.media.api.MediaItemDTO;
import com.flowzone.post.internal.dto.PostDTO;
import com.flowzone.media.internal.entity.Attachments;
import com.flowzone.post.internal.entity.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Content/ActorSnapshot embed đã bị bỏ: Post giờ có text/html phẳng, owner là FK sang User,
 * media nằm ở bảng attachments. Mapper chỉ dựng DTO đọc ra — Post được build tay trong service
 * vì phải gắn quan hệ owner reference chứ không map thuần field.
 * {@code likes} trả rỗng ở đây; service nào cần danh sách thật thì set sau từ PostLikeRepository.
 */
@Mapper(componentModel = "spring")
public interface PostMapper {

    @Mapping(target = "userId", source = "owner.id")
    @Mapping(target = "content", expression = "java(toContentDTO(post))")
    @Mapping(target = "likes", expression = "java(new java.util.ArrayList<String>())")
    PostDTO toPostDTO(Post post);

    ContentDTO toContentDTO(Post post);

    @Mapping(target = "attachmentId", source = "id")
    @Mapping(target = "type", source = "resourceType")
    MediaItemDTO toMediaItemDTO(Attachments media);
}
