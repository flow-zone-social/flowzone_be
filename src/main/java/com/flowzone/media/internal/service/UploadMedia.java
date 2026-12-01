package com.flowzone.media.internal.service;

import com.flowzone.media.api.MediaItemDTO;
import com.flowzone.media.api.AttachmentType;
import org.springframework.web.multipart.MultipartFile;

public interface UploadMedia {
    MediaItemDTO[] uploadMedia(MultipartFile[] files, AttachmentType type);
    MediaItemDTO uploadSingleMedia(MultipartFile file);
    MediaItemDTO uploadSingleMedia(MultipartFile file, AttachmentType type);
}
