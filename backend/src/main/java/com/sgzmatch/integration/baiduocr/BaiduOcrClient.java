package com.sgzmatch.integration.baiduocr;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sgzmatch.services.recognition.ImagePreprocessService;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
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
public class BaiduOcrClient {

    private static final Logger log = LoggerFactory.getLogger(BaiduOcrClient.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder().build();
    private final ImagePreprocessService preprocessService;
    private final String apiKey;
    private final String secretKey;
    private final String tokenUrl;
    private final String highAccUrl;
    private final String generalBasicUrl;
    private final double minConfidence;
    private volatile boolean highAccAvailable = true;

    private volatile String accessToken;
    private volatile Instant tokenExpireAt = Instant.EPOCH;

    public BaiduOcrClient(ImagePreprocessService preprocessService,
                         @Value("${app.ocr.api-key:}") String apiKey,
                         @Value("${app.ocr.secret-key:}") String secretKey,
                         @Value("${app.ocr.token-url:https://aip.baidubce.com/oauth/2.0/token}") String tokenUrl,
                         @Value("${app.ocr.high-acc-url:https://aip.baidubce.com/rest/2.0/ocr/v1/general_high_acc}") String highAccUrl,
                         @Value("${app.ocr.general-basic-url:https://aip.baidubce.com/rest/2.0/ocr/v1/general_basic}") String generalBasicUrl,
                         @Value("${app.ocr.min-confidence:0.85}") double minConfidence) {
        this.preprocessService = preprocessService;
        this.apiKey = apiKey;
        this.secretKey = secretKey;
        this.tokenUrl = tokenUrl;
        this.highAccUrl = highAccUrl;
        this.generalBasicUrl = generalBasicUrl;
        this.minConfidence = minConfidence;
    }

    public List<Map<String, Object>> recognizeHeroBlocks(String imageRef) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (!highAccAvailable) {
            List<ImagePreprocessService.HeroRegionCrop> blocks = preprocessService.splitHeroRegions(imageRef);
            if (!blocks.isEmpty()) {
                for (ImagePreprocessService.HeroRegionCrop block : blocks) {
                    OcrLine nameLine = recognizeSingle(Path.of(block.nameImagePath()));
                    if (nameLine == null || nameLine.words().isBlank()) {
                        continue;
                    }
                    Map<String, Object> row = new HashMap<>();
                    row.put("heroNameRaw", nameLine.words());
                    row.put("starRaw", "");
                    row.put("confidence", nameLine.confidence());
                    row.put("rowIndex", block.index());
                    result.add(row);
                    try {
                        Thread.sleep(120L);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
            if (!result.isEmpty()) {
                return result;
            }
            return mapLinesToRows(recognizeAllLines(Path.of(imageRef)));
        }
        List<ImagePreprocessService.HeroRegionCrop> blocks = preprocessService.splitHeroRegions(imageRef);
        if (!blocks.isEmpty()) {
            for (ImagePreprocessService.HeroRegionCrop block : blocks) {
                OcrLine nameLine = recognizeSingle(Path.of(block.nameImagePath()));
                OcrLine starLine = recognizeSingle(Path.of(block.starImagePath()));
                if (nameLine == null || nameLine.words().isBlank()) {
                    continue;
                }
                if (nameLine.confidence() < minConfidence * 0.8d) {
                    continue;
                }
                Map<String, Object> row = new HashMap<>();
                row.put("heroNameRaw", nameLine.words());
                row.put("starRaw", starLine == null ? "" : starLine.words());
                row.put("confidence", nameLine.confidence());
                row.put("rowIndex", block.index());
                result.add(row);
            }
        }

        if (result.isEmpty()) {
            result = mapLinesToRows(recognizeAllLines(Path.of(imageRef)));
        }
        if (result.isEmpty()) {
            log.warn("OCR produced no hero rows for imageRef={}", imageRef);
        }
        return result;
    }

    public Map<String, Object> recognize(String category, String imageRef) {
        if ("HERO".equals(category)) {
            List<Map<String, Object>> heroes = recognizeHeroBlocks(imageRef);
            if (!heroes.isEmpty()) {
                return heroes.get(0);
            }
            return Map.of("heroNameRaw", "", "starRaw", "", "confidence", 0.0);
        }
        OcrLine line = recognizeSingle(Path.of(imageRef));
        if (line == null) {
            return Map.of("tacticName", "", "confidence", 0.0);
        }
        return Map.of("tacticName", line.words(), "confidence", line.confidence());
    }

    private OcrLine recognizeSingle(Path imagePath) {
        try {
            String token = getAccessToken();
            String imageBase64 = Base64.getEncoder().encodeToString(Files.readAllBytes(imagePath));
            String body = "image=" + URLEncoder.encode(imageBase64, StandardCharsets.UTF_8)
                + "&detect_direction=true"
                + "&probability=true"
                + "&detect_language=false";

            JsonNode root = invokeOcr(token, body, pickPrimaryEndpoint());
            if (root == null) {
                return null;
            }
            if (root.has("error_code")) {
                String errorCode = root.path("error_code").asText();
                String errorMsg = root.path("error_msg").asText();
                if ("6".equals(errorCode)) {
                    highAccAvailable = false;
                    log.info("Baidu OCR switched to general_basic because high-acc permission is unavailable: {}", errorMsg);
                    root = invokeOcr(token, body, generalBasicUrl);
                    if (root == null || root.has("error_code")) {
                        log.warn("Baidu general_basic OCR failed after fallback, error_code={} error_msg={}",
                            root == null ? "null" : root.path("error_code").asText(),
                            root == null ? "null" : root.path("error_msg").asText());
                        return null;
                    }
                } else {
                    log.warn("Baidu OCR error_code={} error_msg={}", errorCode, errorMsg);
                    return null;
                }
            }
            JsonNode wordsResult = root.path("words_result");
            if (!wordsResult.isArray() || wordsResult.isEmpty()) {
                return null;
            }

            String words = wordsResult.get(0).path("words").asText("").trim();
            JsonNode probability = wordsResult.get(0).path("probability");
            double conf = probability.path("average").asDouble(0.0);
            if (conf == 0.0) {
                conf = 0.9;
            }
            if (words.isEmpty()) {
                return null;
            }
            return new OcrLine(words, conf);
        } catch (Exception ex) {
            log.warn("Baidu OCR single recognition exception: {}", ex.getMessage());
            return null;
        }
    }

    private List<OcrLine> recognizeAllLines(Path imagePath) {
        try {
            String token = getAccessToken();
            String imageBase64 = Base64.getEncoder().encodeToString(Files.readAllBytes(imagePath));
            String body = "image=" + URLEncoder.encode(imageBase64, StandardCharsets.UTF_8)
                + "&detect_direction=true"
                + "&probability=true"
                + "&detect_language=false";
            JsonNode root = invokeOcr(token, body, pickPrimaryEndpoint());
            if (root == null) {
                return List.of();
            }
            if (root.has("error_code")) {
                String errorCode = root.path("error_code").asText();
                String errorMsg = root.path("error_msg").asText();
                if ("6".equals(errorCode)) {
                    highAccAvailable = false;
                    log.info("Baidu OCR all-lines switched to general_basic because high-acc permission is unavailable: {}", errorMsg);
                    root = invokeOcr(token, body, generalBasicUrl);
                    if (root == null || root.has("error_code")) {
                        log.warn("Baidu all-lines general_basic fallback failed, error_code={} error_msg={}",
                            root == null ? "null" : root.path("error_code").asText(),
                            root == null ? "null" : root.path("error_msg").asText());
                        return List.of();
                    }
                } else {
                    log.warn("Baidu OCR all-lines error_code={} error_msg={}", errorCode, errorMsg);
                    return List.of();
                }
            }
            JsonNode wordsResult = root.path("words_result");
            if (!wordsResult.isArray() || wordsResult.isEmpty()) {
                return List.of();
            }
            List<OcrLine> out = new ArrayList<>();
            for (JsonNode node : wordsResult) {
                String words = node.path("words").asText("").trim();
                if (words.isEmpty()) {
                    continue;
                }
                JsonNode probability = node.path("probability");
                double conf = probability.path("average").asDouble(0.0);
                if (conf == 0.0) {
                    conf = 0.9;
                }
                out.add(new OcrLine(words, conf));
            }
            return out;
        } catch (Exception ex) {
            log.warn("Baidu OCR all-lines recognition exception: {}", ex.getMessage());
            return List.of();
        }
    }

    private synchronized String getAccessToken() throws Exception {
        if (accessToken != null && tokenExpireAt.isAfter(Instant.now().plusSeconds(120))) {
            return accessToken;
        }

        if (apiKey == null || apiKey.isBlank() || secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("Baidu OCR api-key/secret-key is empty");
        }
        String tokenBody = "grant_type=client_credentials"
            + "&client_id=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8)
            + "&client_secret=" + URLEncoder.encode(secretKey, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(tokenUrl))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(tokenBody))
            .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("Baidu OCR token http status=" + response.statusCode() + ", body=" + response.body());
        }
        JsonNode root = objectMapper.readTree(response.body());
        if (root.has("error")) {
            throw new IllegalStateException("Baidu OCR token error=" + root.path("error_description").asText(root.path("error").asText()));
        }
        String token = root.path("access_token").asText("");
        long expiresIn = root.path("expires_in").asLong(0);
        if (token.isEmpty()) {
            throw new IllegalStateException("Baidu OCR token request failed");
        }
        accessToken = token;
        tokenExpireAt = Instant.now().plusSeconds(Math.max(300, expiresIn));
        return accessToken;
    }

    private JsonNode invokeOcr(String token, String body, String endpointUrl) throws Exception {
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpointUrl + "?access_token=" + token))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Baidu OCR http status={} body={}", response.statusCode(), response.body());
                return null;
            }
            JsonNode root = objectMapper.readTree(response.body());
            if (root.has("error_code") && "18".equals(root.path("error_code").asText()) && attempt < 2) {
                try {
                    Thread.sleep(300L * (attempt + 1));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                continue;
            }
            return root;
        }
        return null;
    }

    private String pickPrimaryEndpoint() {
        return highAccAvailable ? highAccUrl : generalBasicUrl;
    }

    private List<Map<String, Object>> mapLinesToRows(List<OcrLine> lines) {
        List<Map<String, Object>> rows = new ArrayList<>();
        int idx = 0;
        for (OcrLine line : lines) {
            if (line.confidence() < minConfidence * 0.7d) {
                continue;
            }
            Map<String, Object> row = new HashMap<>();
            row.put("heroNameRaw", line.words());
            row.put("starRaw", "");
            row.put("confidence", line.confidence());
            row.put("rowIndex", idx++);
            rows.add(row);
        }
        return rows;
    }

    public record OcrLine(String words, double confidence) {
    }
}
