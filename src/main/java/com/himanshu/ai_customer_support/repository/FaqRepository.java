package com.himanshu.ai_customer_support.repository;

import com.himanshu.ai_customer_support.entity.Faq;
import com.himanshu.ai_customer_support.enums.SyncStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FaqRepository extends JpaRepository<Faq,Long> {

    Optional<Faq> findByVectorStoreId(String vectorStoreId);

    List<Faq> findBySyncStatusIn(List<SyncStatus> statuses);

    long countBySyncStatus(SyncStatus syncStatus);
}
