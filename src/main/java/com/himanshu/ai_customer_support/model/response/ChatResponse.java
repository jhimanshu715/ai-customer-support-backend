package com.himanshu.ai_customer_support.model.response;

public class ChatResponse {

    private Long conversationId;
    private String response;

    public ChatResponse(Long conversationId, String response) {
        this.conversationId = conversationId;
        this.response = response;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public String getResponse() {
        return response;
    }
}
