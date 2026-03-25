package com.slackclone.dao;

import com.slackclone.config.AppConfig;
import com.slackclone.model.Message;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MessageDao {

    /**
     * Fetches paginated messages for a channel, ordered newest first.
     */
    public List<Message> getMessagesForChannel(String channelId, int limit) {
        List<Message> messages = new ArrayList<>();
        String sql = "SELECT m.id, m.channel_id, m.sender_id, u.username AS sender_name, " +
                     "m.content, m.type, m.created_at " +

                     "FROM messages m " +
                     "LEFT JOIN users u ON m.sender_id = u.id " +
                     "WHERE m.channel_id = ? " +
                     "ORDER BY m.created_at DESC LIMIT ?";
        try (Connection conn = AppConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, channelId);
            stmt.setInt(2, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapRow(rs));
                } 
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    /**
     * Saves a new message to the database and returns the generated ID.
     */
    public String saveMessage(String channelId, String senderId, String content, String type) {
        String sql = "INSERT INTO messages (id, channel_id, sender_id, content, type) VALUES (?, ?, ?, ?, ?)";
        String id = UUID.randomUUID().toString();
        try (Connection conn = AppConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.setString(2, channelId);
            stmt.setString(3, senderId);
            stmt.setString(4, content);
            stmt.setString(5, type);
            stmt.executeUpdate();
            return id;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

    }

    private Message mapRow(ResultSet rs) throws SQLException {
        Message m = new Message();
        m.setChannelId(rs.getString("channel_id"));
        m.setId(rs.getString("id"));
        m.setSenderId(rs.getString("sender_id"));
        m.setSenderName(rs.getString("sender_name"));
        m.setContent(rs.getString("content")); 
        m.setType(rs.getString("type"));
        // Convert to ISO 8601 so JS new Date() parses correctly
        Timestamp ts = rs.getTimestamp("created_at");
        m.setCreatedAt(ts != null ? ts.toInstant().toString() : null);
        return m;
    }
}

