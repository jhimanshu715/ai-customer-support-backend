package com.himanshu.ai_customer_support.controller;

import com.himanshu.ai_customer_support.entity.Faq;
import com.himanshu.ai_customer_support.model.request.FaqRequest;
import com.himanshu.ai_customer_support.model.request.FaqUpdateRequest;
import com.himanshu.ai_customer_support.model.response.FaqAnswerResponse;
import com.himanshu.ai_customer_support.service.FaqService;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/faqs")
@CrossOrigin(origins = "http://localhost:5173")
public class FaqController {

    @Autowired
    private FaqService faqService;

    @PostMapping
    public ResponseEntity<String> addFaq(
            @RequestBody FaqRequest request) {

        faqService.addFaq(
                request.getQuestion(),
                request.getAnswer()
        );

        return ResponseEntity.ok("FAQ added successfully");
    }

    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchFaq(
            @RequestParam String question) {

        List<Document> documents = faqService.searchFaq(question);

        List<Map<String, Object>> results = documents.stream()
                .map(document -> Map.<String, Object>of(
                        "content", document.getText(),
                        "metadata", document.getMetadata(),
                        "score", document.getScore() != null
                                ? document.getScore()
                                : 0.0
                ))
                .toList();

        return ResponseEntity.ok(results);
    }

    @PostMapping("/ask")
    public ResponseEntity<FaqAnswerResponse> askQuestion(
            @RequestBody FaqRequest request) {

        FaqAnswerResponse response = faqService.generateAnswer(
                request.getQuestion()
        );

        return ResponseEntity.ok(response);
    }

    /*@GetMapping("/search")
    public ResponseEntity<List<String>> searchFaq(
            @RequestParam String question) {

        List<String> results = faqService.searchFaq(question)
                .stream()
                .map(Document::getText)
                .toList();

        return ResponseEntity.ok(results);
    }*/

    @GetMapping("/getFAQ")
    public ResponseEntity<List<Map<String, Object>>> getAllFaqs() {

        return ResponseEntity.ok(faqService.getAllFaqs());
    }

    @PostMapping("/migrate")
    public ResponseEntity<String> migrateFaqs() {

        faqService.migrateExistingFaqs();

        return ResponseEntity.ok("FAQ migration completed successfully");
    }

    @GetMapping("/admin")
    public ResponseEntity<Page<Faq>> getAllAdminFaqs(
            @PageableDefault(
                    page = 0,
                    size = 5,
                    sort = "id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                faqService.getAllAdminFaqs(pageable)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateFaq(
            @PathVariable Long id,
            @RequestBody FaqUpdateRequest request) {

        faqService.updateFaq(
                id,
                request.getQuestion(),
                request.getAnswer()
        );

        return ResponseEntity.ok("FAQ updated successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFaq(@PathVariable Long id) {

        faqService.deleteFaq(id);

        return ResponseEntity.ok("FAQ deleted successfully");
    }

    @GetMapping("/admin/statistics")
    public ResponseEntity<Map<String, Long>> getFaqStatistics() {
        return ResponseEntity.ok(faqService.getFaqStatistics());
    }

}
