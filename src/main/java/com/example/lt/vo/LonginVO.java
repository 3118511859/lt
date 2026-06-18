package com.example.lt.vo;

import com.example.lt.dto.LoginUserDTO;

import java.io.Serializable;

public class LonginVO implements Serializable {
    private String token;       // JWT令牌
    private Long userId;        // 用户ID
    private String username;    // 用户名
    private String avatar;      // 头像地址

    public void LoginVO() {}

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    /**
     * 构造方法：方便从 LoginUserDTO 转换
     */
    public void LoginVO(String token, LoginUserDTO user) {
        this.token = token;
        if (user != null) {
            this.userId = user.getId();
            this.username = user.getUsername();
            this.avatar = user.getAvatar();
        }
    }
}
