package com.slackclone.web.websocket;

public class WsOutgoingMessage {
    private String type; // e.g. NEW_MESSAGE, TYPING_INDICATOR, PRESENCE_UPDATE
    private Object payload; // Can be a map or specific POJO

    public WsOutgoingMessage(String type, Object payload) {
        this.type = type;
        this.payload = payload;

    }

    public void setType(String type) { this.type = type; }
    public String getType() { return type; }
    public Object getPayload() { return payload; } 
    public void setPayload(Object payload) { this.payload = payload; } 
}

