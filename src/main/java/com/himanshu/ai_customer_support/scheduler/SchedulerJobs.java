package com.himanshu.ai_customer_support.scheduler;

import com.himanshu.ai_customer_support.entity.Conversation;
import com.himanshu.ai_customer_support.enums.ConversationStatus;
import com.himanshu.ai_customer_support.repository.ConversationRepository;
import com.himanshu.ai_customer_support.service.FaqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SchedulerJobs {

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private FaqService faqService;

    @Scheduled(fixedRate = 10000)
    public void checkInactiveConversations() {

        LocalDateTime now = LocalDateTime.now();

        // 1. Mark conversations as WARNING after 1 minutes
        List<Conversation> warningConversations =
                conversationRepository.findInactiveConversations(
                        ConversationStatus.ACTIVE,
                        now.minusMinutes(1)
                );

        for (Conversation conversation : warningConversations) {
            conversation.setStatus(ConversationStatus.WARNING);
        }

        conversationRepository.saveAll(warningConversations);


        // 2. Close conversations after 2 minutes
        List<Conversation> expiredConversations =
                conversationRepository.findInactiveConversations(
                        ConversationStatus.WARNING,
                        now.minusMinutes(2)
                );

        for (Conversation conversation : expiredConversations) {
            conversation.setStatus(ConversationStatus.CLOSED);
        }

        conversationRepository.saveAll(expiredConversations);
    }


    @Scheduled(fixedRate = 60000)
    public void retryFailedFaqs() {
        faqService.retryFailedFaqs();
    }
}
