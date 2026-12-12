package com.example.skillgap.matcher;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkillMatchingServiceTest {

        private final SkillMatchingService skillMatchingService = new SkillMatchingService();

    @Test
    void unrelatedSkillsDoNotReceiveFuzzyMatchCredit() {
        List<Map<String, String>> studentSkills = List.of(Map.of("name", "Docker", "category", "Cloud & DevOps"));
        List<Map<String, String>> jobSkills = List.of(Map.of("name", "Kubernetes", "category", "Cloud & DevOps"));

        Map<String, Object> result = skillMatchingService.computeSimilarity(studentSkills, jobSkills);
        Map<String, Object> kubernetesScore = (Map<String, Object>) ((Map<String, Object>) result.get("skill_scores"))
                .get("Kubernetes");

        assertEquals(0.0, ((Number) kubernetesScore.get("similarity")).doubleValue());
        assertEquals("None", kubernetesScore.get("best_student_match"));
    }
}