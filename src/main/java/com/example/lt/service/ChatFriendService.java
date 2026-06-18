package com.example.lt.service;

import com.example.lt.entity.ChatFriend;

import java.util.List;

public interface ChatFriendService {
    List<ChatFriend> getFriendList(Long userId);

}
