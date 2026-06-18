package com.example.lt.service.impl;

import com.example.lt.dto.ChatMessageDto;
import com.example.lt.entity.ChatMessage;
import com.example.lt.entity.PageQuery;
import com.example.lt.entity.User;
import com.example.lt.mapper.ChatMessageMapper;
import com.example.lt.mapper.UserMapper;
import com.example.lt.service.ChatMessageService;
import com.example.lt.vo.ChatMessageVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ChatMessageServiceImpl implements ChatMessageService {
    @Autowired
    private ChatMessageMapper messageMapper;
    @Autowired
    private UserMapper userMapper;
    @Override
    public void saveMessage(ChatMessageDto dto) {
        // 1. 把 DTO 转成实体类
        ChatMessage message = new ChatMessage();
        message.setSendUserId(dto.getSendUserId());
        message.setReceiveUserId(dto.getReceiveUserId());
        message.setContent(dto.getContent());

        // 2. 设置默认值
        message.setSendTime(LocalDateTime.now());
        message.setIsRead(0);     // 消息默认未读
        message.setIsRecall(0);   // 消息默认未撤回
        message.setGroupId(null); // 私聊消息，groupId为null
        message.setMsgType(1);    // 默认文本消息

        // 3. 调用 Mapper 插入数据库
        messageMapper.insert(message);

    }

    @Override
    public List<ChatMessageVO> getPrivateHistory(Long userId, Long friendId, PageQuery pageQuery) {
        PageHelper.startPage(pageQuery.getPageNum(), pageQuery.getPageSize());
        List<ChatMessage> messages = messageMapper.selectPrivateHistory(userId, friendId);
        if (messages.isEmpty()) {
            return new ArrayList<>();
        }
        // 批量查询发送用户，避免循环查库
        List<Long> sendUserIds = messages.stream()
                .map(ChatMessage::getSendUserId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, User> userMap = userMapper.selectBatchIds(sendUserIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        return messages.stream().map(message -> {
            ChatMessageVO vo = new ChatMessageVO();
            vo.setContent(message.getContent());
            vo.setSendUserId(message.getSendUserId());
            // 赋值接收人ID
            vo.setReceiveUserId(message.getReceiveUserId());

            User sendUser = userMap.get(message.getSendUserId());
            if (sendUser != null) {
                vo.setSendUserNickname(sendUser.getNickname());
            }
            return vo;
        }).collect(Collectors.toList());



    }
}
