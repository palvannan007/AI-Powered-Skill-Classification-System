package com.example.skillgap.matcher;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SkillMatchingService {

    public Map<String, Object> computeSimilarity(List<Map<String, String>> studentSkills, List<Map<String, String>> jdSkills) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (jdSkills == null || jdSkills.isEmpty()) {
            result.put("overall_match_score", 0.0);
            result.put("matched_pairs", new ArrayList<>());
            result.put("skill_scores", new HashMap<>());
            return result;
        }

        if (studentSkills == null || studentSkills.isEmpty()) {
            Map<String, Object> skillScores = new LinkedHashMap<>();
            for (Map<String, String> jdItem : jdSkills) {
                String jdSkill = jdItem.getOrDefault("name", "Unknown");
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("jd_skill", jdSkill);
                item.put("best_student_match", "None");
                item.put("similarity", 0.0);
                item.put("category", jdItem.getOrDefault("category", "General"));
                skillScores.put(jdSkill, item);
            }
            result.put("overall_match_score", 0.0);
            result.put("matched_pairs", new ArrayList<>());
            result.put("skill_scores", skillScores);
            return result;
        }

        List<String> studentNames = new ArrayList<>();
        for (Map<String, String> skill : studentSkills) {
            studentNames.add(skill.getOrDefault("name", ""));
        }

        List<String> jdNames = new ArrayList<>();
        for (Map<String, String> skill : jdSkills) {
            jdNames.add(skill.getOrDefault("name", ""));
        }

        Map<String, Object> skillScores = new LinkedHashMap<>();
        List<List<Object>> matchedPairs = new ArrayList<>();

        for (Map<String, String> jdItem : jdSkills) {
            String jdName = jdItem.getOrDefault("name", "");
            String bestMatchName = "None";
            double bestScore = 0.0;

            for (String studentName : studentNames) {
                if (studentName.equalsIgnoreCase(jdName)) {
                    bestScore = 1.0;
                    bestMatchName = studentName;
                    break;
                }
            }

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("jd_skill", jdName);
            item.put("best_student_match", bestMatchName);
            item.put("similarity", round(bestScore));
            item.put("category", jdItem.getOrDefault("category", "General"));
            skillScores.put(jdName, item);
            matchedPairs.add(List.of(jdName, bestMatchName, round(bestScore)));
        }

        double overall = 0.0;
        if (!skillScores.isEmpty()) {
            double[] vals = skillScores.values().stream()
                    .mapToDouble(v -> (double) ((Map<String, Object>) v).getOrDefault("similarity", 0.0))
                    .toArray();
            double sum = 0.0;
            for (double val : vals) {
                sum += val;
            }
            overall = Math.round((sum / vals.length) * 1000.0) / 10.0;
        }

        result.put("overall_match_score", overall);
        result.put("matched_pairs", matchedPairs);
        result.put("skill_scores", skillScores);
        return result;
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
