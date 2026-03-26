package com.slackclone.web.websocket;

import com.slackclone.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;

import java.util.List; 
import java.util.Map;

public class WsHandshakeInterceptor extends ServerEndpointConfig.Configurator {

    @Override
    public void modifyHandshake(ServerEndpointConfig sec, HandshakeRequest request, HandshakeResponse response) {
        Map<String, List<String>> headers = request.getHeaders();

        // Header name may be "cookie" or "Cookie" depending on client/server – check both
        List<String> cookieHeader = null;
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if ("cookie".equalsIgnoreCase(entry.getKey())) {
                cookieHeader = entry.getValue();
                break;
            }
        }

        String token  = null;

        // Extract the jwt_token from the cookie string
        if (cookieHeader != null) { 
            for (String cookieStr : cookieHeader) {
                for (String part : cookieStr.split(";")) {
                    String trimmed = part.trim();
                    if (trimmed.startsWith("jwt_token=")) {
                        token = trimmed.substring("jwt_token=".length());

                        break;
                    }
                }
                if (token != null) break;
            }
        }

        // Also allow token from query param as fallback (useful for debugging)
        if (token == null) {
            String queryString = request.getQueryString();
            if (queryString != null && queryString.contains("token=")) {
                for (String part : queryString.split("&")) {
                    if (part.startsWith("token=")) {
                        token = part.substring("token=".length()); 
                        break;
                    }
                } 
            }
        }

        if (token != null && JwtUtil.validateToken(token)) {
            String userId = JwtUtil.getUserIdFromToken(token);
            Claims claims = JwtUtil.extractClaims(token);
            String username = (claims != null && claims.containsKey("username"))
                ? (String) claims.get("username") : "User";

            sec.getUserProperties().put("userId", userId);
            sec.getUserProperties().put("username", username);
        } else {
            // Mark as unauthorized – @OnOpen will close the session
            sec.getUserProperties().put("unauthorized", true);
        }
    }
}

