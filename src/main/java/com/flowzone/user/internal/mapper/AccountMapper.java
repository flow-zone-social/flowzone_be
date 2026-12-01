package com.flowzone.user.internal.mapper;

import com.flowzone.user.internal.dto.ProfileDTO;
import com.flowzone.user.internal.dto.ProfileResponse;
import com.flowzone.user.internal.dto.AccountRegisterRequest;
import com.flowzone.user.internal.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    User toEntity(AccountRegisterRequest accountDTO);
//
//    @Mapping(target = "id", source = "id")
//    @Mapping(target = "username", source = "username")
//    AccountResponse toAccountResponse(User account);
    User toEntity(ProfileDTO profileDTO);

    @Mapping(target = "displayName", expression = "java(com.flowzone.user.internal.util.DisplayNameUtils.build(account))")
    ProfileResponse toProfileResponse(User account);
}
