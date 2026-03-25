package com.slackclone.web.servlets;

import com.google.gson.Gson;
import com.slackclone.model.Message;
import com.slackclone.dao.MessageDao;
import com.slackclone.util.JwtUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/messages")
public class MessageServlet extends HttpServlet {

    private final MessageDao messageDao = new MessageDao();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");

        String userId = getUserId(req);
        if (userId == null) { 
            resp.setStatus(401);
            return;
        }

        String channelId = req.getParameter("channelId");
        if (channelId == null || channelId.isEmpty()) {
            resp.setStatus(400);
            return;
        }


        int limit = 50;
        try {
            if (req.getParameter("limit") != null) {
                limit = Integer.parseInt(req.getParameter("limit"));
            }
        } catch (NumberFormatException ignored) {}

        List<Message> messages = messageDao.getMessagesForChannel(channelId, limit);

        // Reverse so oldest is first (UI renders top-to-bottom)
        java.util.Collections.reverse(messages);

        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("data", messages);

        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(result));
        out.flush();
    }

    private String getUserId(HttpServletRequest req) {
        if (req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                if ("jwt_token".equals(c.getName())) {
                    return JwtUtil.getUserIdFromToken(c.getValue());
                }
            }
        }
        return null;
    }
}
