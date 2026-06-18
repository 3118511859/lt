package com.example.lt.controller;


import com.example.lt.annotation.Log;
import com.example.lt.common.Result;
import com.example.lt.dto.LoginDto;
import com.example.lt.dto.RegisterDTO;
import com.example.lt.entity.User;
import com.example.lt.service.UserService;
import com.example.lt.vo.LonginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
@Tag(name="登录模块",description = "用户登录登出")
@RestController
public class LoginController {

    @Autowired
    private UserService userService;

    @Operation(summary = "用户注册接口")
    @Log(module = "用户管理", description = "用户注册")
    @PostMapping("/register")
    public Result register(@RequestBody RegisterDTO dto) {
         userService.register(dto);
         return Result.success("成功");
    }
    @Operation(summary = "用户登录接口")
    @Log(module = "用户管理", description = "用户登录")
    @PostMapping("/login")
    public Result login(@RequestBody LoginDto dto) {
       LonginVO vo= userService.login(dto);
        return Result.success(vo);
    }
    @Operation(summary = "用户退出登录接口")
    @Log(module = "用户管理", description = "用户登出")
    @PostMapping("/logout")
    public Result logout(@RequestHeader(value = "token", required = false) String token) {
        // 调用 Service 完成清理
        userService.logout(token);
        // 只要没抛异常，就是成功
        return Result.success("退出成功");
    }

}