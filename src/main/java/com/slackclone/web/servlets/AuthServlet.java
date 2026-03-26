package com.slackclone.web.servlets;

import com.google.gson.Gson;
import com.slackclone.dao.UserDao;
import com.slackclone.util.JwtUtil;
import com.slackclone.model.User;
import com.slackclone.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet(name = "AuthServlet", urlPatterns = {"/api/auth/*"})
public class AuthServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();

        resp.setContentType("application/json");

        if (pathInfo == null) {
            sendError(resp, 400, "Invalid Action");
            return;
        }

        switch (pathInfo) {
            case "/register":
                handleRegister(req, resp);
                break;
            case "/login":
                handleLogin(req, resp);
                break;
            case "/logout":
                handleLogout(req, resp);
                break;
            default:

                sendError(resp, 404, "Unknown endpoint");
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String json = req.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
        com.google.gson.JsonObject payload = gson.fromJson(json, com.google.gson.JsonObject.class);
        
        String username = payload.has("username") ? payload.get("username").getAsString() : null;
        String email    = payload.has("email")    ? payload.get("email").getAsString()    : null;
        String password = payload.has("password") ? payload.get("password").getAsString() : null;

        if (username == null || email == null || password == null) {
            sendError(resp, 400, "Missing required fields");
            return;
        }

        // Check if user exists
        if (userDao.findByUsername(username) != null || userDao.findByEmail(email) != null) {
            sendError(resp, 409, "Username or email already in use");

            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtil.hashPassword(password));

        if (userDao.createUser(user)) {
            sendSuccess(resp, "Registration successful. Please login.");
        } else {
            sendError(resp, 500, "Database error during registration");
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String json = req.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
        com.google.gson.JsonObject payload = gson.fromJson(json, com.google.gson.JsonObject.class);
        
        String username = payload.has("username") ? payload.get("username").getAsString() : null;
        String password = payload.has("password") ? payload.get("password").getAsString() : null;

        User user = userDao.findByUsername(username);
        if (user == null || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            sendError(resp, 401, "Invalid credentials");
            return;
        }

        // Issue JWT token
        String token = JwtUtil.generateToken(user.getId(), user.getUsername());
        
        // Put JWT in HttpOnly cookie to defend against XSS, but it must be accessible by WS upgrade
        Cookie jwtCookie = new Cookie("jwt_token", token);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(false); // In production, must be true for HTTPS
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(86400); // 1 day
        resp.addCookie(jwtCookie);

        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("email", user.getEmail());
        
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("data", data);

        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(result));
        out.flush();
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Cookie jwtCookie = new Cookie("jwt_token", "");
        jwtCookie.setHttpOnly(true);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0); // Delete cookie
        resp.addCookie(jwtCookie);
        sendSuccess(resp, "Logged out successfully");
    }

    private void sendError(HttpServletResponse resp, int statusCode, String message) throws IOException {
        resp.setStatus(statusCode);
        Map<String, String> error = new HashMap<>();
        error.put("status", "error");
        error.put("message", message);
        
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(error));
        out.flush();
    }

    private void sendSuccess(HttpServletResponse resp, String message) throws IOException {
        Map<String, String> success = new HashMap<>();
        success.put("status", "success");
        success.put("message", message);
        
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(success));
        out.flush();
    }
}

