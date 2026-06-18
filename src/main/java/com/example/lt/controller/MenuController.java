package com.example.lt.controller;

import com.example.lt.annotation.Log;
import com.example.lt.common.Result;
import com.example.lt.dto.LoginUserDTO;
import com.example.lt.dto.RouteDTO;
import com.example.lt.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@Tag(name="菜单模块",description = "获取菜单")
@RestController
@RequestMapping("/menu")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    /**
     * 获取当前登录用户动态路由（前端侧边栏）
     * 无需额外权限校验：登录后自动根据自身角色返回可见菜单
     */
    @Operation(summary = "用户菜单接口")
    @Log(module = "用户菜单列表", description = "用户获取菜单")
    @GetMapping("/route")
    public Result getUserRoute() {
        // 从Security上下文获取当前登录用户
        LoginUserDTO loginUser = (LoginUserDTO) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<RouteDTO> routeTree = menuService.getUserRouteTree(loginUser.getId());
        return Result.success(routeTree);
    }
}