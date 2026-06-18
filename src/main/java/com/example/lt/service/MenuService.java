package com.example.lt.service;

import com.example.lt.dto.RouteDTO;
import org.springframework.stereotype.Service;

import java.util.List;

public interface MenuService {/**
 * 获取当前登录用户动态路由树形列表
 * @param userId 登录用户ID
 * @return 树形路由
 */
List<RouteDTO> getUserRouteTree(Long userId);
}
