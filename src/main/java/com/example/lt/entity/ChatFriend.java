package com.example.lt.entity;

import java.time.LocalDateTime;

public class ChatFriend {

    private Long id;
    private Long userId;          // 当前用户ID
    private Long friendUserId;    // 好友ID
    private String friendNickname; // 好友备注名
    private Integer blackFlag;    // 是否拉黑（0=正常，1=拉黑）
    private LocalDateTime addTime;
    private Integer delFlag;      // 逻辑删除（0=正常，1=删除）

    public ChatFriend(Long id, Long userId, Long friendUserId, String friendNickname, Integer blackFlag, LocalDateTime addTime, Integer delFlag) {
        this.id = id;
        this.userId = userId;
        this.friendUserId = friendUserId;
        this.friendNickname = friendNickname;
        this.blackFlag = blackFlag;
        this.addTime = addTime;
        this.delFlag = delFlag;
    }

    public ChatFriend() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getFriendUserId() {
        return friendUserId;
    }

    public void setFriendUserId(Long friendUserId) {
        this.friendUserId = friendUserId;
    }

    public String getFriendNickname() {
        return friendNickname;
    }

    public void setFriendNickname(String friendNickname) {
        this.friendNickname = friendNickname;
    }

    public Integer getBlackFlag() {
        return blackFlag;
    }

    public void setBlackFlag(Integer blackFlag) {
        this.blackFlag = blackFlag;
    }

    public LocalDateTime getAddTime() {
        return addTime;
    }

    public void setAddTime(LocalDateTime addTime) {
        this.addTime = addTime;
    }

    public Integer getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(Integer delFlag) {
        this.delFlag = delFlag;
    }
}
