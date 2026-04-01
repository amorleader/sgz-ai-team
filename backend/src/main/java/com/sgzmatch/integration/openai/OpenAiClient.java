package com.sgzmatch.integration.openai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OpenAiClient {

    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final long timeoutMs;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OpenAiClient(@Value("${app.ai.base-url}") String baseUrl,
                        @Value("${app.ai.api-key}") String apiKey,
                        @Value("${app.ai.model}") String model,
                        @Value("${app.ai.timeout-ms:30000}") long timeoutMs) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.timeoutMs = timeoutMs;
    }

    public List<String> generateRecommendationChunks(Map<String, Object> context) {
        String script = String.valueOf(context.getOrDefault("scriptCode", "S1剧本"));
        String scenario = String.valueOf(context.getOrDefault("scenarioType", "OPENING"));
        List<String> chunks = new ArrayList<>();
        try {
            String prompt = "你是三国志战略版配队助手。根据剧本=" + script + " 场景=" + scenario
                + " 输出一套队伍，必须包含：阵容、战力优先原因、克制分析、战法说明。";
            String body = objectMapper.writeValueAsString(Map.of(
                "model", model,
                "messages", List.of(
                    Map.of("role", "system", "content", "你是专业配队顾问，回答请简洁结构化。"),
                    Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.4
            ));

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(Duration.ofMillis(timeoutMs))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

            HttpClient client = HttpClient.newBuilder().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode root = objectMapper.readTree(response.body());
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            if (content.isBlank()) {
                throw new IllegalStateException("empty ai response");
            }
            chunks.add("基于剧本 " + script + " 与场景 " + scenario + " 生成推荐中...\\n");
            chunks.add(content);
        } catch (Exception ex) {
            chunks.add("AI服务调用失败，返回降级结果。\\n");
            chunks.add("阵容一：关羽 + 张飞 + 赵云，战力优先。\\n");
            chunks.add("克制分析：对慢速法队优势，规避高爆发先手。\\n");
            chunks.add("战法说明：盛气凌敌 + 横扫千军 + 破阵摧坚。\\n");
        }
        return chunks;
    }
}
