package com.himanshu.ai_customer_support.repository;

import com.himanshu.ai_customer_support.entity.Conversation;
import com.himanshu.ai_customer_support.enums.ConversationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation,Long> {
    List<Conversation> findAllByOrderByCreatedAtDesc();

    @Modifying
    @Transactional
    @Query("""
    UPDATE Conversation c
    SET c.lastActivityAt = COALESCE(c.lastActivityAt, c.createdAt),
        c.status = :status
    WHERE c.lastActivityAt IS NULL OR c.status IS NULL
""")
    void initializeLastActivity(
            @Param("status") ConversationStatus status
    );

    @Modifying
    @Transactional
    @Query("""
    UPDATE Conversation c
    SET c.lastActivityAt = CURRENT_TIMESTAMP,
        c.status = :status
    WHERE c.id = :conversationId
""")
    void updateLastActivity(
            @Param("conversationId") Long conversationId,
            @Param("status") ConversationStatus status
    );

    @Query("""
    SELECT c FROM Conversation c
    WHERE c.status = :status
    AND c.lastActivityAt <= :inactiveTime
""")
    List<Conversation> findInactiveConversations(
            @Param("status") ConversationStatus status,
            @Param("inactiveTime") LocalDateTime inactiveTime
    );
}
