package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {
    // 注入Mapper
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    // 获取用户信息 GET /user/info?uid=xxx
    @GetMapping("/info")
    public Result<User> getUserById(@RequestParam Integer uid){
        User user = userService.getUserById(uid);
        return Result.success(user);
    }

    // 更新昵称、头像 POST /user/update
    @PostMapping("/update")
    public Result<String> updateUser(@RequestBody User user){
        boolean ok = userService.updateUserInfo(user);
        if(ok){
            return Result.success("success");
        }else{
            return Result.fail("修改失败");
        }
    }

    // 用户登录接口 GET /user/login
    @GetMapping("/login")
    public Result<User> login(@RequestParam String username, @RequestParam String password){
        User user = userMapper.selectByUsernameAndPwd(username, password);
        if (user == null){
            return Result.fail("账号密码错误");
        }
        return Result.success(user);
    }
 // 注册接口 POST /user/register
    @PostMapping("/register")
    public Result<String> register(@RequestBody User user){
        boolean registerOk = userService.registerUser(user.getUsername(), user.getPassword());
        if(registerOk){
            return Result.success("success");
        }else{
            return Result.fail("用户名已被注册");
        }
    }
}