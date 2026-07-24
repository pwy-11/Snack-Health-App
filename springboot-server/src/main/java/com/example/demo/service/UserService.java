package com.example.demo.service;

import com.example.demo.entity.User;

public interface UserService {
    User getUserById(Integer uid);
    boolean updateUserInfo(User user);
    boolean registerUser(String username, String password);
}