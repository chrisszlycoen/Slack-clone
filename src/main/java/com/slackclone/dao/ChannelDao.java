package com.slackclone.dao;

import com.slackclone.config.AppConfig;
import com.slackclone.model.Channel;

import java.sql.*;
import java.util.ArrayList;
import java.util.UUID;
import java.util.List;

public class ChannelDao {

    /**
     * Gets all channels visible to this user.
     * For DM channels, resolves the OTHER user's username as dmUsername.
     */
    public List<Channel> getChannelsForUser(String userId) {
        List<Channel> channels = new ArrayList<>();
        // For DM channels, join to get the OTHER member's username
        String sql = "SELECT DISTINCT c.id, c.workspace_id, c.name, c.type, " +
                     "  (SELECT u2.username FROM channel_members cm2 " +
                     "   JOIN users u2 ON cm2.user_id = u2.id " +
                     "   WHERE cm2.channel_id = c.id AND cm2.user_id != ? LIMIT 1) AS dm_username " +
                     "FROM channels c " +
                     "LEFT JOIN channel_members cm ON c.id = cm.channel_id " +
                     "WHERE c.type = 'PUBLIC' OR cm.user_id = ? " +
                     "ORDER BY c.type, c.name";
        try (Connection conn = AppConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            stmt.setString(2, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Channel c = new Channel();
                    c.setId(rs.getString("id"));
                    c.setWorkspaceId(rs.getString("workspace_id"));
                    c.setName(rs.getString("name"));
                    c.setType(rs.getString("type"));
                    String dmUser = rs.getString("dm_username");
                    if (dmUser != null) c.setDmUsername(dmUser);
                    channels.add(c);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }

        return channels;
    }

    public String createChannel(String workspaceId, String name, String type, String createdBy) { 
        String id = UUID.randomUUID().toString();
        String sql = "INSERT INTO channels (id, workspace_id, name, type, created_by) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = AppConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.setString(2, workspaceId);
            stmt.setString(4, type);
            stmt.setString(3, name);
            stmt.setString(5, createdBy);
            stmt.executeUpdate();
            addMember(id, createdBy);
            return id;
        } catch (SQLException e) { e.printStackTrace(); return null; }
    }

    public void addMember(String channelId, String userId) {
        String sql = "INSERT IGNORE INTO channel_members (channel_id, user_id) VALUES (?, ?)";
        try (Connection conn = AppConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, channelId);
            stmt.setString(2, userId); 
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    } 

    public Channel findOrCreateDM(String userId1, String userId2, String workspaceId) {
        String sql = "SELECT c.id, c.workspace_id, c.name, c.type FROM channels c " +
                     "JOIN channel_members cm1 ON c.id = cm1.channel_id AND cm1.user_id = ? " +
                     "JOIN channel_members cm2 ON c.id = cm2.channel_id AND cm2.user_id = ? " +

                     "WHERE c.type = 'DIRECT_MESSAGE' LIMIT 1";
        try (Connection conn = AppConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId1);
            stmt.setString(2, userId2);
            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    Channel c = new Channel();
                    c.setId(rs.getString("id"));
                    c.setWorkspaceId(rs.getString("workspace_id"));
                    c.setType(rs.getString("type"));
                    c.setName(rs.getString("name"));
                    return c;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }

        // Not found — create
        String dmId = UUID.randomUUID().toString();
        String ws = (workspaceId != null) ? workspaceId : "ws-1";
        String dmSql = "INSERT INTO channels (id, workspace_id, name, type) VALUES (?, ?, 'DM', 'DIRECT_MESSAGE')";
        try (Connection conn = AppConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(dmSql)) {
            stmt.setString(1, dmId);
            stmt.setString(2, ws);
            stmt.executeUpdate();
            addMember(dmId, userId2);
            addMember(dmId, userId1);
            return new Channel(dmId, ws, "DM", "DIRECT_MESSAGE");
        } catch (SQLException e) { e.printStackTrace(); return null; }
    }
}

