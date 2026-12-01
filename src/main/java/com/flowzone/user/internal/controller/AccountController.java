package com.flowzone.user.internal.controller;

import com.flowzone.shared.response.ApiResponse;
import com.flowzone.user.internal.dto.ChangePasswordRequest;
import com.flowzone.user.internal.dto.AccountResponse;
import com.flowzone.user.internal.dto.AccountStatisticRegisterDTO;
import com.flowzone.user.internal.dto.AccountStatisticRegisterLongDateDTO;
import com.flowzone.user.internal.dto.ManageUserResponse;
import com.flowzone.shared.response.SearchPageResponse;
import com.flowzone.shared.exception.StatusCode;
import com.flowzone.user.internal.service.AccountService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
@RequestMapping("/account")
@Slf4j
public class AccountController {

    AccountService accountService;

    @GetMapping("/{userId}")
    public ApiResponse<AccountResponse> getAccount(@PathVariable String userId) {
        return ApiResponse.<AccountResponse>builder()
                .statusCode(StatusCode.SUCCESS.getCode())
                .message(StatusCode.SUCCESS.getMessage())
                .data(accountService.getUser(userId))
                .build();
    }

    @PutMapping("/change-password")
    public ApiResponse<Void> changePassword(
            @RequestBody @Valid ChangePasswordRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        accountService.changePassword(jwt.getSubject(), request.getOldPassword(), request.getNewPassword());
        return ApiResponse.<Void>builder()
                .statusCode(StatusCode.PASSWORD_CHANGED.getCode())
                .message(StatusCode.PASSWORD_CHANGED.getMessage())
                .build();
    }

    @GetMapping("/exists")
    public ApiResponse<Map<String, Boolean>> existsAccountByUserId(@RequestParam String userId) {
        Map<String, Boolean> exists = new HashMap<>();
        exists.put("exists", accountService.existsById(userId));
        return ApiResponse.<Map<String, Boolean>>builder()
                .data(exists)
                .message("User ID existence checked successfully")
                .build();
    }

    @GetMapping("/statistics_register_today")
    public ApiResponse<List<AccountStatisticRegisterDTO>> statisticsRegister(@RequestParam("date_time") String dateTime) {
        LocalDate date = LocalDate.parse(dateTime);
        LocalDateTime startDate = date.atStartOfDay();
        LocalDateTime endDate = date.atTime(23, 59, 59);
        List<AccountStatisticRegisterDTO> res = accountService.countByCreatedAtByHours(startDate, endDate);
        return ApiResponse.<List<AccountStatisticRegisterDTO>>builder()
                .data(res)
                .message("Retrieved account registration statistics for date " + date + " successfully")
                .build();
    }

    @GetMapping("/statistics_register_start_end")
    public ApiResponse<List<AccountStatisticRegisterLongDateDTO>> statisticsRegisterStartEnd(
            @RequestParam("startDate") String startDateRe, @RequestParam("endDate") String endDateRe) {
        LocalDate start = LocalDate.parse(startDateRe);
        LocalDate end = LocalDate.parse(endDateRe);
        List<AccountStatisticRegisterLongDateDTO> res = accountService.countByCreatedAtByStartEnd(
                start.atStartOfDay(), end.atTime(23, 59, 59));
        return ApiResponse.<List<AccountStatisticRegisterLongDateDTO>>builder()
                .data(res)
                .message("Retrieved statistics from " + start + " to " + end + " successfully")
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ApiResponse<List<ManageUserResponse>> getAllUsers() {
        return ApiResponse.<List<ManageUserResponse>>builder()
                .data(accountService.getAllUsers())
                .message("Users retrieved successfully")
                .build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/ban")
    public ApiResponse<Object> banAccount(@RequestParam("user_id") String userId) {
        return ApiResponse.<Object>builder()
                .data(accountService.banUser(userId))
                .message("User banned successfully")
                .build();
    }

    @GetMapping("/profile")
    public ApiResponse<AccountResponse> getProfile(@AuthenticationPrincipal Jwt jwt){
        return ApiResponse.<AccountResponse>builder()
                .data(accountService.getProfile(jwt.getSubject()))
                .message("User information retrieved successfully")
                .build();
    }

    @GetMapping("/search")
    public ApiResponse<SearchPageResponse<AccountResponse>> searchUsers(
            @RequestParam("q") String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ApiResponse.<SearchPageResponse<AccountResponse>>builder()
                .data(accountService.searchUsers(keyword, page, size))
                .message("User search completed successfully")
                .build();
    }

}