package com.example.lt.service.impl;

import com.example.lt.entity.ChatFriend;
import com.example.lt.mapper.CharFriendMapper;
import com.example.lt.service.ChatFriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class ChatFriendServiceImpl implements ChatFriendService {
    @Autowired
    CharFriendMapper charFriendMapper;

    @Override
    public List<ChatFriend> getFriendList(Long userId) {
       return charFriendMapper.selectFriendList(userId);
    }
}
