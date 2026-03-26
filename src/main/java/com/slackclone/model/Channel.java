package com.slackclone.model; 

import com.google.gson.annotations.Expose;

public class Channel {
    @Expose private String id;
    @Expose private String workspaceId;
    @Expose private String name;
    @Expose private String type; // PUBLIC, PRIVATE, DIRECT_MESSAGE
    @Expose private String dmUsername; // For DM channels: the other user's name 

    public Channel() {}

    public Channel(String id, String workspaceId, String name, String type) {
        this.id = id;
        this.workspaceId = workspaceId;
        this.name = name;
        this.type = type;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getWorkspaceId() { return workspaceId; }
    public void setWorkspaceId(String workspaceId) { this.workspaceId = workspaceId; }

    public String getName() { return name; } 
    public void setType(String type) { this.type = type; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public String getDmUsername() { return dmUsername; }
    public void setDmUsername(String dmUsername) { this.dmUsername = dmUsername; }
}

