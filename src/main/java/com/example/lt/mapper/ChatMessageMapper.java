package com.example.lt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lt.entity.ChatMessage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    // 插入消息
    @Insert("INSERT INTO chat_message(send_user_id, receive_user_id, group_id, msg_type, content, file_url, is_read, is_recall, send_time) " +
            "VALUES(#{sendUserId}, #{receiveUserId}, #{groupId}, #{msgType}, #{content}, #{fileUrl}, #{isRead}, #{isRecall}, #{sendTime})")
    int insert(ChatMessage message);

    // 查询和某人的私聊历史
    @Select("SELECT * FROM chat_message " +
            "WHERE (send_user_id = #{userId} AND receive_user_id = #{friendId}) " +
            "OR (send_user_id = #{friendId} AND receive_user_id = #{userId}) " +
            "ORDER BY send_time ASC")
    List<ChatMessage> selectPrivateHistory(@Param("userId") Long userId, @Param("friendId") Long friendId);
}
