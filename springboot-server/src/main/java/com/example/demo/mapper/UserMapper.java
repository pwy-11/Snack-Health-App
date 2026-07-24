package com.example.demo.mapper;

import com.example.demo.entity.User;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper // 必须加
public interface UserMapper {
    // 根据uid查询用户
    @Select("select * from user where uid = #{uid}")
    User selectById(Integer uid);

    // 更新昵称、头像
    @Update("UPDATE user SET nickname=#{nickname},avatar=#{avatar} WHERE uid=#{uid}")
    int updateUserInfo(User user);

    // 登录查询
    @Select("select * from user where username=#{username} and password=#{password}")
    User selectByUsernameAndPwd(@Param("username") String username, @Param("password") String password);
 // 判断用户名是否已存在
    @Select("SELECT COUNT(*) FROM user WHERE username = #{username}")
    int countUsername(@Param("username") String username);

    // 新增用户注册，默认nickname=账号名，avatar空
    @Insert("INSERT INTO user(username,password,nickname,avatar) VALUES(#{username},#{password},#{username},'')")
    int insertNewUser(User user);
}
