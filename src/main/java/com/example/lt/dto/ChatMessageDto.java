package com.example.lt.dto;

import java.time.LocalDateTime;

public class ChatMessageDto{
    public ChatMessageDto(Long id, Long sendUserId, String sendUserAvatar, String sendUserNickname, Long receiveUserId, Long groupId, Integer msgType, String content, String fileUrl, Integer isRead, LocalDateTime sendTime) {
        this.id = id;
        this.sendUserId = sendUserId;
        this.sendUserAvatar = sendUserAvatar;
        this.sendUserNickname = sendUserNickname;
        this.receiveUserId = receiveUserId;
        this.groupId = groupId;
        this.msgType = msgType;
        this.content = content;
        this.fileUrl = fileUrl;
        this.isRead = isRead;
        this.sendTime = sendTime;
    }

    public ChatMessageDto() {
    }
    public ChatMessageDto(Long sendUserId,Long receiveUserId,String content){
        this.sendUserId = sendUserId;
        this.receiveUserId = receiveUserId;
        this.content = content;
        this.msgType = 1; // 默认文本消息
        this.isRead = 0;
        this.sendTime = LocalDateTime.now();

}

    private Long id;
    private Long sendUserId;
    private String sendUserAvatar; // 额外：发送者头像
    private String sendUserNickname; // 额外：发送者昵称
    private Long receiveUserId;
    private Long groupId;
    private Integer msgType;
    private String content;
    private String fileUrl;
    private Integer isRead;
    private LocalDateTime sendTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSendUserId() {
        return sendUserId;
    }

    public void setSendUserId(Long sendUserId) {
        this.sendUserId = sendUserId;
    }

    public String getSendUserAvatar() {
        return sendUserAvatar;
    }

    public void setSendUserAvatar(String sendUserAvatar) {
        this.sendUserAvatar = sendUserAvatar;
    }

    public String getSendUserNickname() {
        return sendUserNickname;
    }

    public void setSendUserNickname(String sendUserNickname) {
        this.sendUserNickname = sendUserNickname;
    }

    public Long getReceiveUserId() {
        return receiveUserId;
    }

    public void setReceiveUserId(Long receiveUserId) {
        this.receiveUserId = receiveUserId;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public Integer getMsgType() {
        return msgType;
    }

    public void setMsgType(Integer msgType) {
        this.msgType = msgType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public Integer getIsRead() {
        return isRead;
    }

    public void setIsRead(Integer isRead) {
        this.isRead = isRead;
    }

    public LocalDateTime getSendTime() {
        return sendTime;
    }

    public void setSendTime(LocalDateTime sendTime) {
        this.sendTime = sendTime;
    }
}

