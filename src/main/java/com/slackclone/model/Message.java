package com.slackclone.model;

import com.google.gson.annotations.Expose;

public class Message {
    @Expose
    private String id;
    @Expose
    private String channelId;
    @Expose

    private String senderId;
    @Expose
    private String senderName;
    @Expose 
    private String content;
    @Expose
    private String type;
    @Expose
    private String createdAt;

    public Message() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getChannelId() { return channelId; }
    public void setChannelId(String channelId) { this.channelId = channelId; }
    public String getSenderId() { return senderId; } 
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getType() { return type; } 
    public void setType(String type) { this.type = type; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}

