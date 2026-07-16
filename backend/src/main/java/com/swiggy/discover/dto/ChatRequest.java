package com.swiggy.discover.dto;

import lombok.Data;
import java.util.List;

@Data
public class ChatRequest {
    private Long userId;
    private List<ChatMessage> messages;
}
