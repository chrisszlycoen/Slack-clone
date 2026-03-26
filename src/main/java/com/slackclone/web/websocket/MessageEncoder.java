package com.slackclone.web.websocket;

import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import com.google.gson.Gson;
import jakarta.websocket.EndpointConfig;

public class MessageEncoder implements Encoder.Text<WsOutgoingMessage> {
    private static final Gson gson = new Gson(); 

    @Override 
    public String encode(WsOutgoingMessage msg) throws EncodeException {

        return gson.toJson(msg);
    }

    @Override
    public void init(EndpointConfig config) {}

    @Override

    public void destroy() {} 
}

