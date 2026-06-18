package com.example.lt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lt.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;
@Mapper
@Component
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据角色ID集合查询菜单
     */
    @Select("<script>" +
            "SELECT DISTINCT sm.* FROM sys_menu sm " +
            "LEFT JOIN sys_role_menu srm ON sm.id = srm.menu_id " +
            "WHERE srm.role_id IN " +
            "<foreach collection='roleIds' item='id' open='(' separator=',' close=')'>#{id}</foreach> " +
            "AND sm.del_flag = 0 AND sm.status = 1 " +
            "ORDER BY sm.parent_id, sm.sort" +
            "</script>")
    List<SysMenu> selectMenuListByRoleIds(@Param("roleIds") List<Long> roleIds);


    @Select("SELECT DISTINCT sm.id,sm.parent_id,sm.menu_name,sm.path,sm.icon,sm.menu_type,sm.sort " +
            "FROM sys_user_role sur " +
            "INNER JOIN sys_role_menu srm ON sur.role_id = srm.role_id " +
            "INNER JOIN sys_menu sm ON srm.menu_id = sm.id " +
            "WHERE sur.user_id = #{userId} AND sm.del_flag = 0 AND sm.status = 1 AND sm.menu_type IN (1,2) " +
            "ORDER BY sm.sort ASC")
    List<SysMenu> selectUserRouteMenu(@Param("userId") Long userId);
}