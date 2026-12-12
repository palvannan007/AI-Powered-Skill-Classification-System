package com.example.skillgap.nlp;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class SkillExtractorService {

    private final TaxonomyLoader taxonomyLoader;
    private final TextPreprocessor textPreprocessor;

    public SkillExtractorService(TaxonomyLoader taxonomyLoader, TextPreprocessor textPreprocessor) {
        this.taxonomyLoader = taxonomyLoader;
        this.textPreprocessor = textPreprocessor;
    }

    public List<Map<String, String>> extractSkills(String text) {
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        }

        String cleanedText = textPreprocessor.normalize(text);
        String lowerText = cleanedText.toLowerCase(Locale.ROOT);
        Map<String, Map<String, String>> resultMap = new LinkedHashMap<>();

        for (Map.Entry<String, TaxonomyLoader.SkillEntry> entry : taxonomyLoader.load().entrySet()) {
            String alias = entry.getKey();
            TaxonomyLoader.SkillEntry skillEntry = entry.getValue();
            if (containsAlias(lowerText, alias)) {
                String canonical = skillEntry.getName();
                Map<String, String> item = new LinkedHashMap<>();
                item.put("name", canonical);
                item.put("category", skillEntry.getCategory());
                item.put("matched_text", alias);
                resultMap.putIfAbsent(canonical.toLowerCase(Locale.ROOT), item);
            }
        }

        if (resultMap.isEmpty()) {
            for (String token : textPreprocessor.tokenize(cleanedText)) {
                if (token.length() >= 2 && token.matches("[a-zA-Z0-9#+.-]+")) {
                    String lowerToken = token.toLowerCase(Locale.ROOT);
                    if (lowerToken.contains("python") || lowerToken.contains("java") || lowerToken.contains("react")
                            || lowerToken.contains("docker") || lowerToken.contains("sql") || lowerToken.contains("ml")
                            || lowerToken.contains("ai")) {
                        Map<String, String> item = new LinkedHashMap<>();
                        item.put("name", token);
                        item.put("category", "Extracted Skill");
                        item.put("matched_text", token);
                        resultMap.putIfAbsent(lowerToken, item);
                    }
                }
            }
        }

        List<Map<String, String>> result = new ArrayList<>(resultMap.values());
        result.sort((a, b) -> a.get("name").compareToIgnoreCase(b.get("name")));
        return result;
    }

    private boolean containsAlias(String text, String alias) {
        String expression = "(?<![\\p{L}\\p{N}])" + Pattern.quote(alias.toLowerCase(Locale.ROOT))
                + "(?![\\p{L}\\p{N}])";
        return Pattern.compile(expression).matcher(text).find();
    }

    public String parsePdfText(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    public String computeHash(String text) {
        if (text == null || text.isBlank()) {
            return "none";
        }
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(text.trim().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.substring(0, 12);
        } catch (Exception e) {
            return Integer.toHexString(text.hashCode());
        }
    }

}
