package com.flowzone.user.internal.service;

import com.flowzone.user.api.ActorSnapshotDTO;
import com.flowzone.shared.response.ApiResponse;
import com.flowzone.user.internal.dto.AccountRegisterRequest;
import com.flowzone.user.internal.dto.DuplicationRequest;
import com.flowzone.user.internal.dto.AccountResponse;
import com.flowzone.user.internal.dto.AccountStatisticRegisterDTO;
import com.flowzone.user.internal.dto.AccountStatisticRegisterLongDateDTO;
import com.flowzone.user.internal.dto.DuplicationResponse;
import com.flowzone.user.internal.dto.ManageUserResponse;
import com.flowzone.shared.response.SearchPageResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface AccountService {
    AccountResponse persistAccount(AccountRegisterRequest request);
    AccountResponse getUser(String id);
    void resetPassword(String email, String newPassword);
    ApiResponse<DuplicationResponse> checkDuplication(DuplicationRequest request);
    void changePassword(String userId, String oldPassword, String newPassword);
    boolean existsById(String id);
    List<AccountStatisticRegisterDTO> countByCreatedAtByHours(LocalDateTime startDay, LocalDateTime endDay);
    List<AccountStatisticRegisterLongDateDTO> countByCreatedAtByStartEnd(LocalDateTime startDay, LocalDateTime endDay);
    String banUser(String userId);
    AccountResponse getProfile (String userId);
    ActorSnapshotDTO getOwner(String userId);
    List<ManageUserResponse> getAllUsers();
    SearchPageResponse<AccountResponse> searchUsers(String keyword, int page, int size);
}
