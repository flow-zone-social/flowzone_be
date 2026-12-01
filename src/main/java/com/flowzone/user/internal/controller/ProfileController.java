package com.flowzone.user.internal.controller;

import com.flowzone.shared.response.ApiDataCursor;
import com.flowzone.shared.response.ApiResponse;
import com.flowzone.post.internal.dto.PostResponse;
import com.flowzone.user.internal.dto.ProfileResponse;
import com.flowzone.user.internal.dto.UpdateProfileRequest;
import com.flowzone.user.internal.dto.AccountResponse;
import com.flowzone.user.internal.service.AccountService;
import com.flowzone.post.internal.service.PostService;
import com.flowzone.user.internal.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
@RequestMapping("/profile")
@Slf4j
public class ProfileController {

    AccountService accountService;
    ProfileService profileService;
    PostService postService;

    @GetMapping("/{followee_id}")
    public ApiResponse<AccountResponse> getProfile(@PathVariable(name = "followee_id") String followee) {
        log.info("followee: {}", followee);
        return ApiResponse.<AccountResponse>builder()
                .data(accountService.getUser(followee))
                .message("User information retrieved successfully")
                .build();
    }

    @GetMapping()
    public ApiResponse<AccountResponse> getProfileOwner(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.<AccountResponse>builder()
                .data(accountService.getUser(jwt.getSubject()))
                .message("User information retrieved successfully")
                .build();
    }

    @GetMapping("/post")
    public ApiResponse<ApiDataCursor<PostResponse>> getPostProfile(@RequestParam(name = "user_id") String userId ,@RequestParam(name = "last_item") String lastItem,
                                                                   @RequestParam(name = "created_at") String createAt) {
        return ApiResponse.<ApiDataCursor<PostResponse>>builder()
                .data(postService.getMyPost(userId, lastItem, createAt))
                .message("User information retrieved successfully")
                .build();
    }

    @PutMapping("/update")
    public ApiResponse<AccountResponse> updateProfile(
            @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ApiResponse.<AccountResponse>builder()
                .data(profileService.updatePersonalInfo(request, jwt.getSubject()))
                .message("Profile updated successfully")
                .build();
    }

    @PutMapping("/update-avatar")
    public ApiResponse<ProfileResponse> updateAvatar(@RequestParam("file") MultipartFile file, @AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        return ApiResponse.<ProfileResponse>builder()
                .data(profileService.updateAvatar(file, userId))
                .message("Avatar updated successfully")
                .build();
    }

    @PutMapping("/update-background")
    public ApiResponse<ProfileResponse> updateBackground(@RequestParam("file") MultipartFile file, @AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        return ApiResponse.<ProfileResponse>builder()
                .data(profileService.updateBackground(file, userId))
                .message("Background updated successfully")
                .build();
    }

//    @GetMapping("/images")
//    public ApiResponse<>
}
