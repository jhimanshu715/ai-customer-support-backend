package com.himanshu.ai_customer_support.model.response;

import java.util.List;
import java.util.Map;

public record FaqAnswerResponse(
        String answer,
        List<FaqSourceResponse> sources
) {

    public record FaqSourceResponse(
            String content,
            Map<String, Object> metadata,
            double score
    ) {
    }
}
