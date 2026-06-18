package com.example.lt.service;

import com.example.lt.common.Result;
import com.example.lt.dto.LoginUserDTO;
import com.example.lt.dto.RegisterDTO;
import com.example.lt.entity.User;
import com.example.lt.dto.LoginDto;
import com.example.lt.vo.LonginVO;
import org.springframework.stereotype.Service;

import java.util.List;


public interface UserService {
    // 注册
    void register(RegisterDTO dto);
    // 注册
    LonginVO login(LoginDto dto);

    //退出
    void  logout(String token);
    // 获取当前登录用户信息
    User getCurrentUser();


    /**
     * 给用户分配角色
     * @param userId 用户ID
     * @param roleIdList 角色ID集合
     */
    void assignUserRole(Long userId, List<Long> roleIdList);


    /**
     * 根据用户ID获取用户登录权限封装对象（Security上下文专用）
     * @param userId 用户ID
     * @return 携带角色、权限集合的LoginUserDTO
     */
    LoginUserDTO getLoginUserAuthority(Long userId);
}


