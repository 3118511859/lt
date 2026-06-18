package com.example.lt.entity;



import java.time.LocalDateTime;


public class ChatMessage {
    private Long id;
    private Long sendUserId;
    private Long receiveUserId;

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

    public Integer getIsRecall() {
        return isRecall;
    }

    public void setIsRecall(Integer isRecall) {
        this.isRecall = isRecall;
    }

    public LocalDateTime getSendTime() {
        return sendTime;
    }

    public void setSendTime(LocalDateTime sendTime) {
        this.sendTime = sendTime;
    }

    public ChatMessage() {}
    public ChatMessage(Long id, Long sendUserId, Long receiveUserId, Long groupId, Integer msgType, String content, String fileUrl, Integer isRead, Integer isRecall, LocalDateTime sendTime) {
        this.id = id;
        this.sendUserId = sendUserId;
        this.receiveUserId = receiveUserId;
        this.groupId = groupId;
        this.msgType = msgType;
        this.content = content;
        this.fileUrl = fileUrl;
        this.isRead = isRead;
        this.isRecall = isRecall;
        this.sendTime = sendTime;
    }

    private Long groupId; // 私聊可以先不用，传null
    private Integer msgType; // 1=文本 2=图片/文件
    private String content;
    private String fileUrl;
    private Integer isRead;
    private Integer isRecall;
    private LocalDateTime sendTime;
}