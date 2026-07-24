package com.example.snack;
import com.google.gson.annotations.SerializedName;

public class User {
    private int uid;
    private String username;    // 登录账号
    private String password;
    private String nickname;    // 昵称（可编辑）
    @SerializedName("avatar")
    private String avatarUrl;   // 头像地址

    // 无参构造
    public User() {}

    // 登录用构造
    public User(int uid, String username, String password) {
        this.uid = uid;
        this.username = username;
        // 默认昵称=账号名
        this.nickname = username;
    }

    public int getUid() {
        return uid;
    }

    public void setUid(int uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        // 空值兜底：没设置昵称就显示账号名
        return nickname == null || nickname.isEmpty() ? username : nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
}