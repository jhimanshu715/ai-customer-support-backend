package com.himanshu.ai_customer_support.controller;

import com.himanshu.ai_customer_support.model.request.ChatRequest;
import com.himanshu.ai_customer_support.model.response.ChatResponse;
import com.himanshu.ai_customer_support.model.response.ConversationResponse;
import com.himanshu.ai_customer_support.model.response.MessagePageResponse;
import com.himanshu.ai_customer_support.model.response.MessageResponse;
import com.himanshu.ai_customer_support.service.ChatService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
@CrossOrigin(origins = "http://localhost:5173")
public class ChatController {

    @Autowired
    private ChatService chatService;


    // Create new conversation
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConversationResponse createConversation() {
        return chatService.createConversation();
    }

    // Send message
    @PostMapping("/{id}/messages")
    public ChatResponse sendMessage(
            @PathVariable Long id,
            @RequestBody ChatRequest request) {

        return chatService.sendMessage(id, request.getMessage());
    }

    // Get chat history
    @GetMapping("/{id}/messages")
    public MessagePageResponse getChatHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return chatService.getChatHistory(id,page,size);
    }

    // Get all conversations
    @GetMapping
    public List<ConversationResponse> getAllConversations() {
        return chatService.getAllConversations();
    }


    /*@GetMapping
    public String chat(@RequestParam String message) {

        return chatService.getResponse(message);
    }*/
}
