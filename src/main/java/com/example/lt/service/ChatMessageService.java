package com.example.lt.service;

import com.example.lt.dto.ChatMessageDto;
import com.example.lt.entity.ChatMessage;
import com.example.lt.entity.PageQuery;
import com.example.lt.vo.ChatMessageVO;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface ChatMessageService {

        /**
         * 保存一条消息
         */
        void saveMessage(ChatMessageDto dto);

        /**
         * 查询与某个用户的私聊历史消息
         * @param userId 当前用户ID
         * @param friendId 好友ID
         * @return 消息列表（按时间升序）
         */
        List<ChatMessageVO> getPrivateHistory(Long userId, Long friendId, PageQuery pageQuery);

}
