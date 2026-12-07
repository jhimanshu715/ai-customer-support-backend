package com.himanshu.ai_customer_support.model.response;

import java.time.LocalDateTime;

public class MessageResponse {
    private Long id;
    private String sender;
    private String content;
    private LocalDateTime createdAt;

    public MessageResponse(
            Long id,
            String sender,
            String content,
            LocalDateTime createdAt) {

        this.id = id;
        this.sender = sender;
        this.content = content;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getSender() {
        return sender;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
