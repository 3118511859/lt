package com.example.lt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.lt.dto.LoginUserDTO;
import com.example.lt.entity.User;
import com.example.lt.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MyUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    public MyUserDetailsService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 先查 User 实体
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getDelFlag, 0)); // 过滤已删除用户

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }

        // 禁用拦截（你表用online_status）
        if (user.getStatus() == 0) {
            throw new LockedException("账号已被封禁，禁止登录");
        }

        // 2. 复制基础字段到 LoginUserDTO
        LoginUserDTO loginUserDTO = new LoginUserDTO();
        BeanUtils.copyProperties(user, loginUserDTO);

        // ========== 新增：加载角色、权限集合 ==========
        Long userId = user.getId();
        // 调用你封装好的权限查询方法
        List<String> roleKeyList = userMapper.selectRoleKeysByUserId(userId);
        List<String> permList = userMapper.selectPermissionByUserId(userId);
        // 赋值给DTO，供getAuthorities封装鉴权信息
        loginUserDTO.setRoleKeyList(roleKeyList);
        loginUserDTO.setPermissionList(permList);

        return loginUserDTO;
    }
}