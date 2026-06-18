package com.example.lt.service.impl;

import com.example.lt.dto.RouteDTO;
import com.example.lt.entity.SysMenu;
import com.example.lt.mapper.SysMenuMapper;
import com.example.lt.service.MenuService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
@Service
public class MenuServiceImpl implements MenuService {

    private final SysMenuMapper menuMapper;

    public MenuServiceImpl(SysMenuMapper menuMapper) {
        this.menuMapper = menuMapper;
    }

    @Override
    public List<RouteDTO> getUserRouteTree(Long userId) {

        // 1. 查询用户所有可见路由（目录+页面，过滤按钮）
        List<SysMenu> menuList = menuMapper.selectUserRouteMenu(userId);
        // 2. 实体转路由DTO
        List<RouteDTO> allRouteList = menuList.stream().map(menu -> {
            RouteDTO dto = new RouteDTO();
            dto.setId(menu.getId());
            dto.setParentId(menu.getParentId());
            dto.setMenuName(menu.getMenuName());
            dto.setPath(menu.getPath());
            dto.setIcon(menu.getIcon());
            return dto;
        }).toList();
        // 3. 递归组装树形，根节点parentId=0
        return buildRouteTree(allRouteList, 0L);



    }






    /**
     * 递归构建树形路由
     * @param allList 全部路由数据
     * @param parentId 父ID
     * @return 子节点集合
     */
    private List<RouteDTO> buildRouteTree(List<RouteDTO> allList, Long parentId) {
        List<RouteDTO> childList = new ArrayList<>();
        for (RouteDTO route : allList) {
            if (route.getParentId().equals(parentId)) {
                // 递归查询子节点
                List<RouteDTO> children = buildRouteTree(allList, route.getId());
                route.setChildren(children);
                childList.add(route);
            }
        }
        return childList;
    }
}
