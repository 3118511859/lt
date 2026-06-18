package com.example.lt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lt.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;
@Mapper
@Component
public interface SysRoleMapper extends BaseMapper<SysRole> {
    /**
     * 根据用户ID查询用户所有角色
     */
    @Select("SELECT sr.* FROM sys_role sr " +
            "LEFT JOIN sys_user_role sur ON sr.id = sur.role_id " +
            "WHERE sur.user_id = #{userId} AND sr.del_flag = 0 AND sr.status = 1")
    List<SysRole> selectRoleListByUserId(@Param("userId") Long userId);
}
