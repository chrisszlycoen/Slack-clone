package com.slackclone.web.servlets; 

import com.google.gson.Gson;
import com.slackclone.dao.UserDao;
import com.slackclone.model.User;
import com.slackclone.util.JwtUtil; 
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@WebServlet("/api/users")
public class UserServlet extends HttpServlet { 


    private final UserDao userDao = new UserDao();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        String userId = getUserId(req);
        if (userId == null) { resp.setStatus(401); return; }

        List<User> users = userDao.getAllUsers();
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("data", users);

        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(result));
        out.flush();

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

