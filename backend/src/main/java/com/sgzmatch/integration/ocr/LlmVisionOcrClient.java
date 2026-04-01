package com.sgzmatch.integration.ocr;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LlmVisionOcrClient {

    private static final Logger log = LoggerFactory.getLogger(LlmVisionOcrClient.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder().build();
    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final long timeoutMs;

    public LlmVisionOcrClient(@Value("${app.ocr.base-url:https://yinli.one/v1/chat/completions}") String baseUrl,
                              @Value("${app.ocr.api-key:}") String apiKey,
                              @Value("${app.ocr.model:gpt-4.1-mini}") String model,
                              @Value("${app.ocr.timeout-ms:30000}") long timeoutMs) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.timeoutMs = timeoutMs;
    }

    public List<Map<String, Object>> recognizeHeroes(String imageRef) {
        String userPrompt = "你是《三国志战略版》截图识别器。只提取武将信息。"
            + "严格输出JSON对象，格式为{\"heroes\":[{\"heroName\":\"\",\"redStarLevel\":0,\"faction\":\"\"}]}，"
            + "不要输出任何额外文本。redStarLevel只能是0到5整数，faction仅允许魏/蜀/吴/群/晋。";
        JsonNode data = invokeVision(userPrompt, imageRef);
        List<Map<String, Object>> heroes = new ArrayList<>();
        if (data == null || !data.path("heroes").isArray()) {
            return heroes;
        }
        for (JsonNode node : data.path("heroes")) {
            String heroName = node.path("heroName").asText("").trim();
            if (heroName.isBlank()) {
                continue;
            }
            int redStarLevel = normalizeStar(node.path("redStarLevel").asInt(0));
            String faction = normalizeFaction(node.path("faction").asText("未知阵营"));
            Map<String, Object> row = new HashMap<>();
            row.put("heroName", heroName);
            row.put("redStarLevel", redStarLevel);
            row.put("faction", faction);
            row.put("confidence", 0.98d);
            heroes.add(row);
        }
        return heroes;
    }

    public List<Map<String, Object>> recognizeTactics(String imageRef) {
        String userPrompt = "你是《三国志战略版》截图识别器。提取战法名称和战法类型。"
            + "严格输出JSON对象，格式为{\"tactics\":[{\"tacticName\":\"\",\"tacticType\":\"\"}]}。"
            + "不要输出任何额外文本。tacticType只允许：指挥、主动、被动、兵种。";
        JsonNode data = invokeVision(userPrompt, imageRef);
        List<Map<String, Object>> tactics = new ArrayList<>();
        if (data == null || !data.path("tactics").isArray()) {
            return tactics;
        }
        for (JsonNode node : data.path("tactics")) {
            String tacticName = node.path("tacticName").asText("").trim();
            if (tacticName.isBlank()) {
                continue;
            }
            Map<String, Object> row = new HashMap<>();
            row.put("tacticName", tacticName);
            row.put("tacticType", normalizeTacticType(node.path("tacticType").asText("主动")));
            row.put("confidence", 0.98d);
            tactics.add(row);
        }
        return tactics;
    }

    private JsonNode invokeVision(String userPrompt, String imageRef) {
        try {
            if (apiKey == null || apiKey.isBlank()) {
                throw new IllegalStateException("OCR model api-key is empty");
            }
            String imageBase64 = Base64.getEncoder().encodeToString(Files.readAllBytes(Path.of(imageRef)));
            String requestBody = objectMapper.writeValueAsString(Map.of(
                "model", model,
                "temperature", 0,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                    Map.of("role", "system", "content", "你是严格JSON输出的OCR识别助手。"),
                    Map.of(
                        "role", "user",
                        "content", List.of(
                            Map.of("type", "text", "text", userPrompt),
                            Map.of("type", "image_url", "image_url", Map.of("url", "data:image/png;base64," + imageBase64))
                        )
                    )
                )
            ));

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(Duration.ofMillis(timeoutMs))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("LLM OCR http status={} body={}", response.statusCode(), response.body());
                return null;
            }
            JsonNode root = objectMapper.readTree(response.body());
            String content = extractMessageContent(root.path("choices").path(0).path("message").path("content"));
            if (content.isBlank()) {
                return null;
            }
            String jsonPart = extractJson(content);
            if (jsonPart.isBlank()) {
                return null;
            }
            return objectMapper.readTree(jsonPart);
        } catch (Exception ex) {
            log.warn("LLM OCR invoke failed: {}", ex.getMessage());
            return null;
        }
    }

    private String extractMessageContent(JsonNode contentNode) {
        if (contentNode == null || contentNode.isMissingNode() || contentNode.isNull()) {
            return "";
        }
        if (contentNode.isTextual()) {
            return contentNode.asText("");
        }
        if (contentNode.isArray()) {
            StringBuilder sb = new StringBuilder();
            for (JsonNode part : contentNode) {
                String text = part.path("text").asText("");
                if (!text.isBlank()) {
                    sb.append(text);
                }
            }
            return sb.toString();
        }
        return contentNode.toString();
    }

    private String extractJson(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```") && trimmed.contains("{")) {
            int firstBrace = trimmed.indexOf('{');
            int lastBrace = trimmed.lastIndexOf('}');
            if (firstBrace >= 0 && lastBrace > firstBrace) {
                return trimmed.substring(firstBrace, lastBrace + 1);
            }
        }
        if (trimmed.startsWith("{")) {
            return trimmed;
        }
        int firstBrace = trimmed.indexOf('{');
        int lastBrace = trimmed.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            return trimmed.substring(firstBrace, lastBrace + 1);
        }
        return "";
    }

    private int normalizeStar(int star) {
        return Math.max(0, Math.min(5, star));
    }

    private String normalizeFaction(String faction) {
        String value = faction == null ? "" : faction.trim();
        if (value.contains("魏")) {
            return "魏国";
        }
        if (value.contains("蜀")) {
            return "蜀国";
        }
        if (value.contains("吴")) {
            return "吴国";
        }
        if (value.contains("群")) {
            return "群雄";
        }
        if (value.contains("晋")) {
            return "晋";
        }
        return "未知阵营";
    }

    private String normalizeTacticType(String tacticType) {
        String value = tacticType == null ? "" : tacticType.trim();
        if (value.contains("指挥")) {
            return "指挥";
        }
        if (value.contains("主动")) {
            return "主动";
        }
        if (value.contains("被动")) {
            return "被动";
        }
        if (value.contains("兵种")) {
            return "兵种";
        }
        return "主动";
    }
}