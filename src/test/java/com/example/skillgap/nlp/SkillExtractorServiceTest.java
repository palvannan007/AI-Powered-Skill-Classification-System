package com.example.skillgap.nlp;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkillExtractorServiceTest {

    private final SkillExtractorService skillExtractorService =
            new SkillExtractorService(new TaxonomyLoader(), new TextPreprocessor());

    @Test
    void doesNotExtractJavaFromJavaScript() {
        List<String> skills = skillExtractorService.extractSkills("JavaScript developer")
                .stream()
                .map(skill -> skill.get("name"))
                .toList();

        assertEquals(List.of("JavaScript"), skills);
    }
}