package com.example.demo.service.impl;

import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public User getUserById(Integer uid) {
        return userMapper.selectById(uid);
    }

    @Override
    public boolean updateUserInfo(User user) {
        return userMapper.updateUserInfo(user) > 0;
    }
    @Override
    public boolean registerUser(String username, String password) {
        // 查重
        int existCount = userMapper.countUsername(username);
        if(existCount > 0){
            return false;
        }
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password);
        newUser.setNickname(username);
        newUser.setAvatar("");
        // 插入数据库
        return userMapper.insertNewUser(newUser) > 0;
    }
}
