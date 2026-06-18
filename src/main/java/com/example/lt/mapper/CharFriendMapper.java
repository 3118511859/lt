package com.example.lt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lt.entity.ChatFriend;
import com.example.lt.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CharFriendMapper extends BaseMapper<ChatMessage> {
    // 查询用户的所有好友（排除拉黑和已删除）
    @Select("SELECT * FROM chat_friend " +
            "WHERE user_id = #{userId} AND black_flag = 0 AND del_flag = 0")
    List<ChatFriend> selectFriendList(@Param("userId") Long userId);
}
