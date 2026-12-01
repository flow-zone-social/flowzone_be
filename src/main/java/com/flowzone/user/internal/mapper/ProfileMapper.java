package com.flowzone.user.internal.mapper;

import com.flowzone.user.internal.dto.AccountRegisterRequest;
import com.flowzone.user.internal.dto.ProfileRegisterRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfileMapper {
    ProfileRegisterRequest toProfileRegister(AccountRegisterRequest request);
}
