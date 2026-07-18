package com.learn.service.impl;

import com.learn.dto.request.UserRequest;
import com.learn.dto.response.UserResponse;
import com.learn.entity.User;
import com.learn.exception.DuplicateResourceException;
import com.learn.exception.ResourceNotFoundException;
import com.learn.mapper.UserMapper;
import com.learn.repository.UserRepository;
import com.learn.service.UserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;

  @Override
  public List<UserResponse> getAllUsers() {
    List<User> users = userRepository.findAll();
    return userMapper.toResponseList(users);
  }

  @Override
  public UserResponse getUserById(Long id) {
    User user =
        userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    return userMapper.toResponse(user);
  }

  @Override
  @Transactional
  public UserResponse createUser(UserRequest request) {
    if (userRepository.existsByEmail(request.getEmail())) {
      throw new DuplicateResourceException("User", "email", request.getEmail());
    }

    User user = userMapper.toEntity(request);
    if (user.getActive() == null) {
      user.setActive(true);
    }
    User savedUser = userRepository.save(user);
    return userMapper.toResponse(savedUser);
  }

  @Override
  @Transactional
  public UserResponse updateUser(Long id, UserRequest request) {
    User user =
        userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));

    // Check email uniqueness if email is being changed
    if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
      if (userRepository.existsByEmail(request.getEmail())) {
        throw new DuplicateResourceException("User", "email", request.getEmail());
      }
    }

    userMapper.updateEntity(request, user);
    User updatedUser = userRepository.save(user);
    return userMapper.toResponse(updatedUser);
  }

  @Override
  @Transactional
  public void deleteUser(Long id) {
    User user =
        userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    userRepository.delete(user);
  }
}
