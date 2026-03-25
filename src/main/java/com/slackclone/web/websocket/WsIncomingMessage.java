package com.slackclone.web.websocket;

public class WsIncomingMessage {
    private String action; // e.g. SEND_MESSAGE, TYPING_START, PRESENCE_UPDATE
    private String channelId;
    private String content; 
    private String fileUrl; // For file sending

    public WsIncomingMessage() {}


    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getChannelId() { return channelId; }
    public void setChannelId(String channelId) { this.channelId = channelId; }
    public String getContent() { return content; } 
    public void setContent(String content) { this.content = content; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
}

