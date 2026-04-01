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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OpenAiClient {

    private static final Logger log = LoggerFactory.getLogger(OpenAiClient.class);

    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final long timeoutMs;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient client;

    public OpenAiClient(@Value("${app.ai.base-url}") String baseUrl,
                        @Value("${app.ai.api-key}") String apiKey,
                        @Value("${app.ai.model}") String model,
                        @Value("${app.ai.timeout-ms:30000}") long timeoutMs) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.timeoutMs = timeoutMs;
        this.client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(timeoutMs))
            .build();
    }

    public List<String> generateRecommendationChunks(Map<String, Object> context) {
        String script = String.valueOf(context.getOrDefault("scriptName", "未知剧本"));
        String scenario = String.valueOf(context.getOrDefault("scenarioType", "OPENING"));
        List<String> chunks = new ArrayList<>();
        try {
            if (apiKey == null || apiKey.isBlank()) {
                throw new IllegalStateException("missing api key");
            }

            String contextJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(context);
            String prompt = "请基于以下上下文进行配队，必须只使用用户已拥有的武将与战法，并严格输出以下5段：\n"
                + "1) 阵容队伍\n"
                + "2) 战法搭配\n"
                + "3) 兵书配置\n"
                + "4) 属性加点\n"
                + "5) 阵容思路\n\n"
                + "上下文JSON：\n" + contextJson;

            String body = objectMapper.writeValueAsString(Map.of(
                "model", model,
                "messages", List.of(
                    Map.of("role", "system", "content", "你是专业三战配队顾问。必须输出结构化中文内容，不可省略5个段落标题。"),
                    Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.4,
                "stream", false
            ));

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(Duration.ofMillis(timeoutMs))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String err = response.body() == null ? "" : response.body();
                throw new IllegalStateException("ai http status=" + response.statusCode() + ", body=" + err);
            }

            JsonNode root = objectMapper.readTree(response.body());
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            if (content.isBlank()) {
                throw new IllegalStateException("empty ai response");
            }
            chunks.add("基于剧本 " + script + " 与场景 " + scenario + " 生成推荐完成。\\n");
            chunks.add(content);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.warn("AI call interrupted: {}", ex.getMessage());
            chunks.add(buildFallback(script, scenario, context));
        } catch (Exception ex) {
            log.warn("AI call failed: {}", ex.getMessage());
            chunks.add(buildFallback(script, scenario, context));
        }
        return chunks;
    }

    private String buildFallback(String script, String scenario, Map<String, Object> context) {
        return "AI服务暂时不可用，返回保底方案。\\n"
            + "剧本：" + script + "，场景：" + scenario + "\\n"
            + "阵容队伍：关羽 / 张飞 / 赵云（保底枪）\\n"
            + "战法搭配：关羽(威谋靡亢+箕形阵)，张飞(盛气凌敌+横扫千军)，赵云(破阵摧坚+所向披靡)\\n"
            + "兵书配置：关羽(后发先至/鬼谋/将威)，张飞(以治击乱/鬼谋/将威)，赵云(胜而益强/武略/胜战)\\n"
            + "属性加点：关羽速度>武力，张飞全武力，赵云武力与速度均衡\\n"
            + "阵容思路：优先控制与先手压制；若已勾选高红优先，则同定位下优先替换为更高红武将。\\n"
            + "上下文摘要：武将数=" + toSize(context.get("heroes")) + "，战法数=" + toSize(context.get("tactics")) + "。\\n";
    }

    private int toSize(Object value) {
        if (value instanceof List<?> list) {
            return list.size();
        }
        return 0;
    }
}
