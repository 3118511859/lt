package com.example.lt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lt.entity.SysUserRole;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.util.List;
@Mapper
@Component
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    /**
     * 删除用户所有角色关联（分配角色前清空）
     */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    void deleteByUserId(@Param("userId") Long userId);


    /**
     * 批量给用户分配多个角色
     * @param userId 用户ID
     * @param roleIdList 待分配角色ID集合
     */
    @Insert("<script>" +
            "INSERT INTO sys_user_role(user_id, role_id, create_time) VALUES " +
            "<foreach collection='roleIdList' item='rid' separator=','>" +
            "(#{userId}, #{rid}, NOW())"+ "</foreach>"+
            "</script>")
    void batchInsert(@Param("userId") Long userId, @Param("roleIdList") List<Long> roleIdList);

}