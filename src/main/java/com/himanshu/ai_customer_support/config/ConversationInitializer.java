package com.himanshu.ai_customer_support.config;

import com.himanshu.ai_customer_support.enums.ConversationStatus;
import com.himanshu.ai_customer_support.repository.ConversationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConversationInitializer {

    @Bean
    public CommandLineRunner initializeConversations(
            ConversationRepository conversationRepository) {

        return args -> conversationRepository.initializeLastActivity(
                ConversationStatus.ACTIVE
        );
    }
}
