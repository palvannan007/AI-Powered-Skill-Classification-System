package com.example.skillgap.nlp;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class TextPreprocessor {

    private static final Pattern NON_ALNUM_PATTERN = Pattern.compile("[^a-zA-Z0-9#+.\\s-]");
    private static final Pattern MULTI_SPACE_PATTERN = Pattern.compile("\\s+");

    public String normalize(String text) {
        if (text == null) {
            return "";
        }
        String cleaned = text.replace("\r", " ").replace("\n", " ");
        cleaned = NON_ALNUM_PATTERN.matcher(cleaned).replaceAll(" ");
        cleaned = MULTI_SPACE_PATTERN.matcher(cleaned).replaceAll(" ").trim();
        return cleaned;
    }

    public List<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        }
        String normalized = normalize(text).toLowerCase(Locale.ROOT);
        String[] tokens = normalized.split("\\s+");
        List<String> result = new ArrayList<>();
        for (String token : tokens) {
            if (!token.isBlank()) {
                result.add(token);
            }
        }
        return result;
    }
}
