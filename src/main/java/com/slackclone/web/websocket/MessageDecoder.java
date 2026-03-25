package com.slackclone.web.websocket;

import com.google.gson.Gson;
import jakarta.websocket.DecodeException;
import jakarta.websocket.Decoder;
import jakarta.websocket.EndpointConfig;


public class MessageDecoder implements Decoder.Text<WsIncomingMessage> {
    private static final Gson gson = new Gson();

    @Override
    public WsIncomingMessage decode(String s) throws DecodeException {
        return gson.fromJson(s, WsIncomingMessage.class);
    }

    @Override
    public boolean willDecode(String s) {
        return (s != null);
    }

    @Override

    public void init(EndpointConfig config) {}

    @Override
    public void destroy() {}
}
