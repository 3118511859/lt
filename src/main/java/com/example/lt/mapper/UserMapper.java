package com.example.lt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lt.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface UserMapper extends BaseMapper<User> {
    /**
     * 根据用户名查询用户（登录用）
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND del_flag = 0")
    User selectByUsername(@Param("username") String username);

    /**
     * 根据用户ID查询角色标识集合
     */
    @Select("SELECT sr.role_key FROM sys_user_role sur " +
            "LEFT JOIN sys_role sr ON sur.role_id = sr.id " +
            "WHERE sur.user_id = #{userId} AND sr.del_flag = 0 AND sr.status = 1")
    List<String> selectRoleKeysByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID查询权限标识集合
     */
    @Select("SELECT DISTINCT sm.permission FROM sys_user_role sur " +
            "LEFT JOIN sys_role_menu srm ON sur.role_id = srm.role_id " +
            "LEFT JOIN sys_menu sm ON srm.menu_id = sm.id " +
            "WHERE sur.user_id = #{userId} AND sm.del_flag = 0 AND sm.status = 1 AND sm.permission IS NOT NULL")
    List<String> selectPermissionByUserId(@Param("userId") Long userId);

}
