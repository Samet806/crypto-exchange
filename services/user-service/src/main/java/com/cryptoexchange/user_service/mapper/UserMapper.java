package com.cryptoexchange.user_service.mapper;

import com.cryptoexchange.user_service.dto.response.UserResponse;
import com.cryptoexchange.user_service.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);

}

