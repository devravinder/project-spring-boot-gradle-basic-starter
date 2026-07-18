package com.learn.service;

import com.learn.dto.request.UserRequest;
import com.learn.dto.response.UserResponse;
import java.util.List;

public interface UserService {

  List<UserResponse> getAllUsers();

  UserResponse getUserById(Long id);

  UserResponse createUser(UserRequest request);

  UserResponse updateUser(Long id, UserRequest request);

  void deleteUser(Long id);
}
