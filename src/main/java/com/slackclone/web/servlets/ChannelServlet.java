package com.slackclone.web.servlets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.slackclone.dao.ChannelDao;
import com.slackclone.model.Channel;
import com.slackclone.util.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.io.PrintWriter;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/api/channels/*")
public class ChannelServlet extends HttpServlet {

    private final ChannelDao channelDao = new ChannelDao();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        String userId = getUserId(req);
        if (userId == null) { resp.setStatus(401); return; }

        List<Channel> channels = channelDao.getChannelsForUser(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("data", channels);
        PrintWriter out = resp.getWriter();
        out.flush();
        out.print(gson.toJson(result));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        String userId = getUserId(req);
        if (userId == null) { resp.setStatus(401); return; }

        String pathInfo = req.getPathInfo();

        if (pathInfo != null && pathInfo.equals("/dm")) {
            handleCreateDM(req, resp, userId);
            return;
        }

        // Create channel
        String json = req.getReader().lines().collect(Collectors.joining());
        JsonObject payload = gson.fromJson(json, JsonObject.class);
        String name = payload.has("name") ? payload.get("name").getAsString() : null;
        String type = payload.has("type") ? payload.get("type").getAsString() : "PUBLIC";

        if (name == null || name.trim().isEmpty()) {
            sendError(resp, 400, "Channel name is required");
            return;
        }

        String channelId = channelDao.createChannel("ws-1", name.trim().toLowerCase().replace(" ", "-"), type, userId);
        if (channelId != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("channelId", channelId);
            result.put("name", name.trim().toLowerCase().replace(" ", "-"));
            PrintWriter out = resp.getWriter();
            out.print(gson.toJson(result));
            out.flush();
        } else {
            sendError(resp, 500, "Failed to create channel");
        }
    }

    private void handleCreateDM(HttpServletRequest req, HttpServletResponse resp, String userId) throws IOException { 
        String json = req.getReader().lines().collect(Collectors.joining());
        JsonObject payload = gson.fromJson(json, JsonObject.class);
        String targetUserId = payload.has("targetUserId") ? payload.get("targetUserId").getAsString() : null;

        if (targetUserId == null) {
            sendError(resp, 400, "targetUserId is required");
            return;
        }

        Channel dm = channelDao.findOrCreateDM(userId, targetUserId, "ws-1");
        if (dm != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("channel", dm);
            PrintWriter out = resp.getWriter();
            out.print(gson.toJson(result));
            out.flush();
        } else {
            sendError(resp, 500, "Failed to create DM");
        }
    }

    private String getUserId(HttpServletRequest req) {
        if (req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                if ("jwt_token".equals(c.getName())) return JwtUtil.getUserIdFromToken(c.getValue());
            }
        }
        return null;
    }

    private void sendError(HttpServletResponse resp, int code, String msg) throws IOException {
        resp.setStatus(code);
        Map<String, String> err = new HashMap<>();
        err.put("message", msg);
        err.put("status", "error");
        resp.getWriter().print(gson.toJson(err));
        resp.getWriter().flush();
    }
}

