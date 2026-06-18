package com.example.lt.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginUserDTO implements UserDetails {

    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    private String signature;
    private String phone;
    private String email;
    private Integer status;
    private LocalDateTime lastLoginTime;

    // 新增：角色标识集合（如 admin、user）
    private List<String> roleKeyList;
    // 新增：接口权限标识集合（如 sys:user:list、sys:friend:add）
    private List<String> permissionList;

    // 无参构造
    public LoginUserDTO() {
    }

    // 全参构造
    public LoginUserDTO(Long id, String username, String password, String nickname, String avatar, String signature,
                        String phone, String email, Integer status, LocalDateTime lastLoginTime,
                        List<String> roleKeyList, List<String> permissionList) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.avatar = avatar;
        this.signature = signature;
        this.phone = phone;
        this.email = email;
        this.status = status;
        this.lastLoginTime = lastLoginTime;
        this.roleKeyList = roleKeyList;
        this.permissionList = permissionList;
    }

    // ================== Spring Security 核心实现（改造重点） ==================
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        // 封装角色（Spring规范角色前缀 ROLE_）
        if (roleKeyList != null && !roleKeyList.isEmpty()) {
            for (String role : roleKeyList) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
            }
        }
        // 封装接口权限
        if (permissionList != null && !permissionList.isEmpty()) {
            for (String perm : permissionList) {
                authorities.add(new SimpleGrantedAuthority(perm));
            }
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    // 账号未过期：固定true
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    // 账号未锁定：onlineStatus=1正常，0禁用锁定
    @Override
    public boolean isAccountNonLocked() {
        return status != null && status == 1;
    }

    // 凭证未过期：固定true
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // 是否启用账号：和锁定逻辑一致
    @Override
    public boolean isEnabled() {
        return status != null && status == 1;
    }

    // ================== Getter & Setter ==================
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }



    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(LocalDateTime lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public List<String> getRoleKeyList() {
        return roleKeyList;
    }

    public void setRoleKeyList(List<String> roleKeyList) {
        this.roleKeyList = roleKeyList;
    }

    public List<String> getPermissionList() {
        return permissionList;
    }

    public void setPermissionList(List<String> permissionList) {
        this.permissionList = permissionList;
    }

    // toString 屏蔽密码，防止日志泄露
    @Override
    public String toString() {
        return "LoginUserDTO{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", nickname='" + nickname + '\'' +
                ", avatar='" + avatar + '\'' +
                ", signature='" + signature + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", status=" + status +
                ", lastLoginTime=" + lastLoginTime +
                ", roleKeyList=" + roleKeyList +
                ", permissionList=" + permissionList +
                '}';
    }
}