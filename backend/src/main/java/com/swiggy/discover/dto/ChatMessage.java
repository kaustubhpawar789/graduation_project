package com.swiggy.discover.dto;

import lombok.Data;

@Data
public class ChatMessage {
    private String role; // "user" or "assistant" or "system"
    private String content;
    
    public ChatMessage() {}
    
    public ChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }
}
