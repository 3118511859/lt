package com.example.lt.dto;

import java.util.List;

public class RouteDTO {
    // 路由id
    private Long id;
    // 父级id
    private Long parentId;
    // 菜单名称（侧边栏标题）
    private String menuName;
    // 前端路由地址 path
    private String path;
    // 菜单图标
    private String icon;
public RouteDTO() {}
    public RouteDTO(Long id, Long parentId, String menuName, String path, String icon, List<RouteDTO> children) {
        this.id = id;
        this.parentId = parentId;
        this.menuName = menuName;
        this.path = path;
        this.icon = icon;
        this.children = children;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getMenuName() {
        return menuName;
    }

    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public List<RouteDTO> getChildren() {
        return children;
    }

    public void setChildren(List<RouteDTO> children) {
        this.children = children;
    }

    // 子路由集合
    private List<RouteDTO> children;

}
