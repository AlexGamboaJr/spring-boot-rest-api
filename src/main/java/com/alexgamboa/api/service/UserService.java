package com.alexgamboa.api.service;

import com.alexgamboa.api.dto.UserRequest;
import com.alexgamboa.api.dto.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse create(UserRequest request);

    UserResponse findById(Long id);

    List<UserResponse> findAll();

    UserResponse update(Long id, UserRequest request);

    void delete(Long id);
}
