package com.himanshu.ai_customer_support.model.response;

import com.himanshu.ai_customer_support.enums.ConversationStatus;

import java.time.LocalDateTime;

public class ConversationResponse {

    private Long conversationId;
    private LocalDateTime createdAt;

    private String title;

    private ConversationStatus status;

    public ConversationStatus getStatus() {
        return status;
    }

    public ConversationResponse(
            Long conversationId,
            LocalDateTime createdAt,
            String title,
            ConversationStatus status) {

        this.conversationId = conversationId;
        this.createdAt = createdAt;
        this.title = title;
        this.status = status;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getTitle(){
        return title;
    }


}
