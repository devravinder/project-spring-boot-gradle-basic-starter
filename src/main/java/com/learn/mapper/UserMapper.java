package com.learn.mapper;

import com.learn.dto.request.UserRequest;
import com.learn.dto.response.UserResponse;
import com.learn.entity.User;
import java.util.List;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

  UserResponse toResponse(User user);

  List<UserResponse> toResponseList(List<User> users);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  User toEntity(UserRequest request);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  void updateEntity(UserRequest request, @MappingTarget User user);
}
