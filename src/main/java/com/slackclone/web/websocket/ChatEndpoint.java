package com.slackclone.web.websocket;


import com.slackclone.dao.MessageDao;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint(
    value = "/ws/chat", 
    configurator = WsHandshakeInterceptor.class,
    decoders = MessageDecoder.class,
    encoders = MessageEncoder.class
)
public class ChatEndpoint {

    // Map UserId -> Set of Sessions (a user can have multiple tabs open)
    private static final Map<String, Set<Session>> userSessions = new ConcurrentHashMap<>();
    // Map UserId -> username (populated on open so we can broadcast names)
    private static final Map<String, String> userNames = new ConcurrentHashMap<>();

    private final MessageDao messageDao = new MessageDao();

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) throws IOException {
        Boolean unauthorized = (Boolean) config.getUserProperties().get("unauthorized");
        if (unauthorized != null && unauthorized) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Unauthorized"));
            return;
        }

        String userId   = (String) config.getUserProperties().get("userId");
        String username = (String) config.getUserProperties().get("username");
        if (username == null) username = "User";

        session.getUserProperties().put("userId", userId);
        session.getUserProperties().put("username", username);

        userNames.put(userId, username);
        userSessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);

        // Broadcast presence online
        broadcastToAll(new WsOutgoingMessage("PRESENCE_UPDATE",
            Map.of("userId", userId, "username", username, "status", "ONLINE")));
    }

    @OnMessage
    public void onMessage(WsIncomingMessage message, Session session) {
        String senderName = (String) session.getUserProperties().get("username");
        String senderId  = (String) session.getUserProperties().get("userId");
        if (senderName == null) senderName = userNames.getOrDefault(senderId, "User");

        if (message.getAction() == null) return;

        switch (message.getAction()) {
            case "SEND_MESSAGE":
                String channelId = message.getChannelId();
                String content   = message.getContent();
                String type      = (message.getFileUrl() != null && !message.getFileUrl().isEmpty()) ? "FILE" : "TEXT";
                String finalContent = type.equals("FILE") ? message.getFileUrl() : content;

                // Persist the message to the DB
                String msgId = messageDao.saveMessage(channelId, senderId, finalContent, type);

                WsOutgoingMessage outMsg = new WsOutgoingMessage("NEW_MESSAGE", Map.of(
                    "messageId",  msgId != null ? msgId : "",
                    "channelId",  channelId,
                    "senderId",   senderId,
                    "senderName", senderName,
                    "content",    finalContent,
                    "type",       type,
                    "createdAt",  new java.util.Date().toString()
                ));
                broadcastToAll(outMsg);
                break;

            case "TYPING_START":
                broadcastToAllExcept(senderId, new WsOutgoingMessage("TYPING_INDICATOR",
                    Map.of("channelId", message.getChannelId(), "userId", senderId, "isTyping", true)));
                break;

            case "TYPING_STOP":
                broadcastToAllExcept(senderId, new WsOutgoingMessage("TYPING_INDICATOR",
                    Map.of("channelId", message.getChannelId(), "userId", senderId, "isTyping", false)));
                break;
        }
    }

    @OnClose
    public void onClose(Session session) {
        String userId = (String) session.getUserProperties().get("userId");
        if (userId != null) {
            Set<Session> sessions = userSessions.get(userId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    userSessions.remove(userId);
                    userNames.remove(userId);
                    broadcastToAll(new WsOutgoingMessage("PRESENCE_UPDATE",
                        Map.of("userId", userId, "status", "OFFLINE")));
                }
            }
        }
    } 

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("WebSocket Error: " + throwable.getMessage());
    }

    private void broadcastToAll(WsOutgoingMessage message) {
        for (Set<Session> sessions : userSessions.values()) {
            for (Session s : sessions) {
                if (s.isOpen()) {
                    try { s.getBasicRemote().sendObject(message); }
                    catch (IOException | EncodeException e) { e.printStackTrace(); }
                }
            }
        }
    }

    private void broadcastToAllExcept(String excludeUserId, WsOutgoingMessage message) {
        for (Map.Entry<String, Set<Session>> entry : userSessions.entrySet()) {
            if (entry.getKey().equals(excludeUserId)) continue;
            for (Session s : entry.getValue()) {
                if (s.isOpen()) {
                    try { s.getBasicRemote().sendObject(message); }
                    catch (IOException | EncodeException e) { e.printStackTrace(); }
                }
            }
        }
    }
}

