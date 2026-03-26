package com.slackclone.web.servlets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import com.slackclone.dao.UserDao;
import com.slackclone.model.User;
import com.slackclone.service.FileStorage;
import com.slackclone.service.LocalDiskStorageImpl;
import com.slackclone.util.JwtUtil;
import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.PrintWriter;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/api/profile/*")
@MultipartConfig(maxFileSize = 1024 * 1024 * 5) // 5MB for avatar
public class ProfileServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();
    private final FileStorage fileStorage = new LocalDiskStorageImpl();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        String userId = getUserId(req);
        if (userId == null) { resp.setStatus(401); return; } 

        User user = userDao.findById(userId);
        if (user == null) { resp.setStatus(404); return; }

        user.setPasswordHash(null); // Don't leak password hash
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("data", user);
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(result));
        out.flush();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        String userId = getUserId(req);
        if (userId == null) { resp.setStatus(401); return; }

        String pathInfo = req.getPathInfo();
        if (pathInfo != null && pathInfo.equals("/avatar")) {
            handleAvatarUpload(req, resp, userId);
        } else {
            // Update display name
            String json = req.getReader().lines().collect(Collectors.joining());
            JsonObject payload = gson.fromJson(json, JsonObject.class);
            String displayName = payload.has("displayName") ? payload.get("displayName").getAsString() : null; 
            if (displayName != null) {
                userDao.updateDisplayName(userId, displayName);
            }
            Map<String, String> result = new HashMap<>();
            result.put("status", "success");
            PrintWriter out = resp.getWriter();
            out.print(gson.toJson(result));
            out.flush();
        }
    }

    private void handleAvatarUpload(HttpServletRequest req, HttpServletResponse resp, String userId) throws ServletException, IOException {
        Part filePart = req.getPart("avatar");
        if (filePart == null) { resp.setStatus(400); return; }

        String fileName = "avatar_" + userId + ".png";
        try {
            String fileUrl = fileStorage.saveFile(fileName, filePart.getInputStream());
            userDao.updateAvatar(userId, fileUrl);

            Map<String, String> result = new HashMap<>();
            result.put("status", "success");
            result.put("avatarUrl", fileUrl);
            PrintWriter out = resp.getWriter();
            out.print(gson.toJson(result));
            out.flush();
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            resp.getWriter().print("{\"status\":\"error\",\"message\":\"Failed to upload avatar\"}");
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
}

