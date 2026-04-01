package com.sgzmatch.services.recognition;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class SgzDictionaryService {

    private static final Pattern INVALID_HERO = Pattern.compile("^[0-9A-Za-z_\\-]{1,}$");
    private static final Pattern CJK = Pattern.compile("[\\u4e00-\\u9fa5]");
    private final List<String> heroes;

    public SgzDictionaryService() {
        this.heroes = loadLines("/dictionaries/sgz_heroes.txt");
    }

    public String normalizeHeroName(String raw) {
        if (raw == null) {
            return null;
        }
        String text = raw.replaceAll("[\\s·・,，.。:：;；|/\\\\]", "")
            .replaceAll("[★☆*✦0-9]", "")
            .trim();
        text = keepCjk(text);
        if (text.isEmpty()) {
            return null;
        }
        if (INVALID_HERO.matcher(text).matches()) {
            return null;
        }
        if (heroes.contains(text)) {
            return text;
        }

        for (String hero : heroes) {
            if (text.contains(hero)) {
                return hero;
            }
            if (hero.contains(text) && text.length() >= 2) {
                return hero;
            }
        }

        String best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (String hero : heroes) {
            int d = levenshtein(text, hero);
            if (d < bestDistance) {
                bestDistance = d;
                best = hero;
            }
        }

        if (best != null && bestDistance <= 2) {
            return best;
        }
        return text.length() >= 2 && text.length() <= 6 ? text : null;
    }

    private String keepCjk(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            if (CJK.matcher(ch).matches()) {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    public int normalizeStarLevel(String raw) {
        if (raw == null || raw.isBlank()) {
            return 4;
        }
        String text = raw.replace("☆", "★").replace("*", "★").replace("✦", "★");
        int stars = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '★') {
                stars++;
            }
        }
        if (stars > 0) {
            return Math.max(1, Math.min(5, stars));
        }

        String digits = text.replaceAll("[^0-9]", "");
        if (!digits.isEmpty()) {
            if (digits.length() >= 4) {
                return 4;
            }
            int n = Integer.parseInt(digits.substring(0, 1));
            return Math.max(1, Math.min(5, n));
        }
        return 4;
    }

    public String formatStars(int level) {
        int n = Math.max(1, Math.min(5, level));
        return "★".repeat(n);
    }

    private List<String> loadLines(String resourcePath) {
        List<String> lines = new ArrayList<>();
        try (InputStream in = getClass().getResourceAsStream(resourcePath)) {
            if (in == null) {
                return lines;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String text = line.trim();
                    if (!text.isEmpty() && !text.startsWith("#")) {
                        lines.add(text);
                    }
                }
            }
        } catch (Exception ignored) {
            return List.of();
        }
        return lines;
    }

    private int levenshtein(String s1, String s2) {
        String a = s1.toLowerCase(Locale.ROOT);
        String b = s2.toLowerCase(Locale.ROOT);
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= b.length(); j++) {
            dp[0][j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }
        return dp[a.length()][b.length()];
    }
}
