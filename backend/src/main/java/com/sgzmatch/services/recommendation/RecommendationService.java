package com.sgzmatch.services.recommendation;

import com.sgzmatch.integration.openai.OpenAiClient;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class RecommendationService {

    private final OpenAiClient openAiClient;

    public RecommendationService(OpenAiClient openAiClient) {
        this.openAiClient = openAiClient;
    }

    public List<String> generateChunks(Map<String, Object> context) {
        return openAiClient.generateRecommendationChunks(context);
    }
}
