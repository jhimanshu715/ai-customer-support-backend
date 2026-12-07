package com.himanshu.ai_customer_support.service;

import com.himanshu.ai_customer_support.entity.Faq;
import com.himanshu.ai_customer_support.enums.SyncStatus;
import com.himanshu.ai_customer_support.model.response.FaqAnswerResponse;
import com.himanshu.ai_customer_support.repository.FaqRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FaqService {

    private final VectorStore vectorStore;

    private final ChatClient chatClient;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private FaqRepository faqRepository;

    public FaqService(VectorStore vectorStore,
                      ChatClient.Builder chatClientBuilder) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClientBuilder.build();
    }

    public void addFaq(String question, String answer) {

        Faq faq = new Faq();
        faq.setQuestion(question);
        faq.setAnswer(answer);
        faq.setSyncStatus(SyncStatus.PENDING);

        faqRepository.save(faq);

        try {

            String content = """
                Question: %s
                Answer: %s
                """.formatted(question, answer);

            String vectorId = UUID.randomUUID().toString();

            Document document = new Document(
                    vectorId,
                    content,
                    Map.of(
                            "category", "FAQ",
                            "faqId", faq.getId()
                    )
            );

            vectorStore.add(List.of(document));

            faq.setVectorStoreId(vectorId);
            faq.setSyncStatus(SyncStatus.SYNCED);

            faqRepository.save(faq);

        } catch (Exception exception) {

            faq.setSyncStatus(SyncStatus.FAILED);
            faqRepository.save(faq);

            throw exception;
        }
    }

    // Search Similar FAQs
    public List<Document> searchFaq(String question) {

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(3)
                .similarityThreshold(0.63)
                .build();

        List<Document> documents =
                vectorStore.similaritySearch(searchRequest);

        documents.forEach(document -> {
            System.out.println("FAQ Content: " + document.getText());
            System.out.println("Similarity Score: " + document.getScore());
        });

        return documents;
    }

    public FaqAnswerResponse generateAnswer(String question) {

        List<Document> documents = searchFaq(question);

        if (documents.isEmpty()) {
            return new FaqAnswerResponse(
                    "Sorry, I couldn't find relevant information in our FAQ knowledge base.",
                    List.of()
            );
        }

        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        String answer = chatClient.prompt()
                .system("""
                    You are an e-commerce customer support assistant.

                    Answer the customer's question using ONLY
                    the information provided in the FAQ context.

                    Do not invent policies or information.

                    If the answer is not available in the context,
                    politely say that you don't have this information.
                    """)
                .user("""
                    FAQ Context:
                    %s

                    Customer Question:
                    %s
                    """.formatted(context, question))
                .call()
                .content();

        List<FaqAnswerResponse.FaqSourceResponse> sources =
                documents.stream()
                        .map(document ->
                                new FaqAnswerResponse.FaqSourceResponse(
                                        document.getText(),
                                        document.getMetadata(),
                                        document.getScore() != null
                                                ? document.getScore()
                                                : 0.0
                                )
                        )
                        .toList();

        return new FaqAnswerResponse(answer, sources);
    }


    public List<Map<String, Object>> getAllFaqs() {

        return jdbcTemplate.query(
                """
                SELECT id, content, metadata
                FROM vector_store
                WHERE metadata->>'category' = 'FAQ'
                ORDER BY id
                """,
                (rs, rowNum) -> {
                    Map<String, Object> faq = new HashMap<>();

                    faq.put("id", rs.getObject("id"));
                    faq.put("content", rs.getString("content"));
                    faq.put("metadata", rs.getString("metadata"));

                    return faq;
                }
        );
    }

    public void migrateExistingFaqs() {

        List<Map<String, Object>> existingFaqs = getAllFaqs();

        for (Map<String, Object> existingFaq : existingFaqs) {

            String vectorStoreId = existingFaq.get("id").toString();
            String content = existingFaq.get("content").toString();

            // Check whether FAQ is already migrated
            if (faqRepository.findByVectorStoreId(vectorStoreId).isPresent()) {
                continue;
            }

            String[] parts = content.split("\\nAnswer:", 2);

            if (parts.length != 2) {
                System.out.println("Invalid FAQ content: " + vectorStoreId);
                continue;
            }

            String question = parts[0]
                    .replaceFirst("^Question:\\s*", "")
                    .trim();

            String answer = parts[1].trim();

            Faq faq = new Faq();
            faq.setQuestion(question);
            faq.setAnswer(answer);
            faq.setVectorStoreId(vectorStoreId);
            faq.setSyncStatus(SyncStatus.SYNCED);

            faqRepository.save(faq);
        }

        System.out.println("FAQ migration completed.");
    }

    public Page<Faq> getAllAdminFaqs(Pageable pageable) {
        return faqRepository.findAll(pageable);
    }

    public void updateFaq(Long id, String question, String answer) {

        Faq faq = faqRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("FAQ not found with id: " + id)
                );

        String oldVectorId = faq.getVectorStoreId();

        faq.setQuestion(question);
        faq.setAnswer(answer);
        faq.setSyncStatus(SyncStatus.PENDING);

        faqRepository.save(faq);

        try {

            String content = """
                Question: %s
                Answer: %s
                """.formatted(question, answer);

            String newVectorId = UUID.randomUUID().toString();

            Document document = new Document(
                    newVectorId,
                    content,
                    Map.of(
                            "category", "FAQ",
                            "faqId", faq.getId()
                    )
            );

            // First add the new document
            vectorStore.add(List.of(document));

            // Update the new vector ID
            faq.setVectorStoreId(newVectorId);
            faqRepository.save(faq);

            // Then delete the old document
            if (oldVectorId != null) {
                vectorStore.delete(List.of(oldVectorId));
            }

            faq.setSyncStatus(SyncStatus.SYNCED);
            faqRepository.save(faq);

        } catch (Exception exception) {

            faq.setSyncStatus(SyncStatus.FAILED);
            faqRepository.save(faq);

            throw exception;
        }
    }


    public void deleteFaq(Long id) {

        Faq faq = faqRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("FAQ not found with id: " + id)
                );

        if (faq.getVectorStoreId() != null) {
            vectorStore.delete(List.of(faq.getVectorStoreId()));
        }

        faqRepository.delete(faq);
    }

    public void retryFailedFaqs() {

        List<Faq> faqs = faqRepository.findBySyncStatusIn(
                List.of(SyncStatus.PENDING, SyncStatus.FAILED)
        );

        for (Faq faq : faqs) {

            try {
                String oldVectorId = faq.getVectorStoreId();

                // Delete old vector document, if available
                if (oldVectorId != null) {
                    vectorStore.delete(List.of(oldVectorId));
                }

                String content = """
                    Question: %s
                    Answer: %s
                    """.formatted(faq.getQuestion(), faq.getAnswer());

                String newVectorId = UUID.randomUUID().toString();

                Document document = new Document(
                        newVectorId,
                        content,
                        Map.of(
                                "category", "FAQ",
                                "faqId", faq.getId()
                        )
                );

                vectorStore.add(List.of(document));

                faq.setVectorStoreId(newVectorId);
                faq.setSyncStatus(SyncStatus.SYNCED);
                faqRepository.save(faq);

                System.out.println("FAQ synced successfully: " + faq.getId());

            } catch (Exception exception) {

                faq.setSyncStatus(SyncStatus.FAILED);
                faqRepository.save(faq);

                System.out.println("FAQ sync failed: " + faq.getId());
                exception.printStackTrace();
            }
        }
    }

    public Map<String, Long> getFaqStatistics() {

        Map<String, Long> statistics = new HashMap<>();

        statistics.put("totalFaqs", faqRepository.count());
        statistics.put("syncedFaqs",
                faqRepository.countBySyncStatus(SyncStatus.SYNCED));
        statistics.put("failedFaqs",
                faqRepository.countBySyncStatus(SyncStatus.FAILED));
        statistics.put("pendingFaqs",
                faqRepository.countBySyncStatus(SyncStatus.PENDING));

        return statistics;
    }

}
