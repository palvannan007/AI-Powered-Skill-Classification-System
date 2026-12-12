package com.example.skillgap.service;

import com.example.skillgap.dto.AnalysisRequest;
import com.example.skillgap.dto.AnalysisResponse;
import com.example.skillgap.matcher.SkillMatchingService;
import com.example.skillgap.model.Evaluation;
import com.example.skillgap.ml.OccupationClassifierService;
import com.example.skillgap.nlp.SkillExtractorService;
import com.example.skillgap.recommender.RecommendationService;
import com.example.skillgap.repository.EvaluationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SkillGapAnalysisService {

    private final SkillExtractorService skillExtractorService;
    private final SkillMatchingService skillMatchingService;
    private final RecommendationService recommendationService;
    private final EvaluationRepository evaluationRepository;
    private final OccupationClassifierService occupationClassifierService;

    public SkillGapAnalysisService(SkillExtractorService skillExtractorService,
                                  SkillMatchingService skillMatchingService,
                                  RecommendationService recommendationService,
                                  EvaluationRepository evaluationRepository,
                                  OccupationClassifierService occupationClassifierService) {
        this.skillExtractorService = skillExtractorService;
        this.skillMatchingService = skillMatchingService;
        this.recommendationService = recommendationService;
        this.evaluationRepository = evaluationRepository;
        this.occupationClassifierService = occupationClassifierService;
    }

    public AnalysisResponse analyze(AnalysisRequest request) {
        String resumeText = request.getResumeText();
        String jobDescription = request.getJobDescription();

        List<Map<String, String>> studentSkills = skillExtractorService.extractSkills(resumeText);
        List<Map<String, String>> jdSkills = skillExtractorService.extractSkills(jobDescription);
        Map<String, Object> matchResult = skillMatchingService.computeSimilarity(studentSkills, jdSkills);

        Map<String, List<Map<String, Object>>> categorized = recommendationService.categorizeGaps(matchResult, jobDescription);
        List<Map<String, Object>> matchedSkills = categorized.getOrDefault("matched_skills", new ArrayList<>());
        List<Map<String, Object>> criticalGaps = categorized.getOrDefault("critical_gaps", new ArrayList<>());
        List<Map<String, Object>> secondaryGaps = categorized.getOrDefault("secondary_gaps", new ArrayList<>());

        List<Map<String, Object>> roadmap = recommendationService.generateRoadmap(criticalGaps, secondaryGaps);

        double overallScore = ((Number) matchResult.getOrDefault("overall_match_score", 0.0)).doubleValue();
        String summary = buildSummary(overallScore, criticalGaps, secondaryGaps, matchedSkills);
        var occupationPrediction = occupationClassifierService.predict(resumeText).orElse(null);

        String jdHash = skillExtractorService.computeHash(jobDescription);
        Evaluation evaluation = new Evaluation(
                LocalDateTime.now(),
                overallScore,
                criticalGaps.size(),
                secondaryGaps.size(),
                matchedSkills.size(),
                jdHash,
                summary,
                occupationPrediction == null ? null : occupationPrediction.category(),
                occupationPrediction == null ? null : occupationPrediction.confidence()
        );
        evaluationRepository.save(evaluation);

        return new AnalysisResponse(
                overallScore,
                matchedSkills,
                criticalGaps,
                secondaryGaps,
                roadmap,
                (Map<String, Object>) matchResult.getOrDefault("skill_scores", new LinkedHashMap<>()),
                occupationPrediction,
                occupationClassifierService.getMetrics(),
                summary
        );
    }

    private String buildSummary(double overallScore, List<Map<String, Object>> criticalGaps,
                               List<Map<String, Object>> secondaryGaps, List<Map<String, Object>> matchedSkills) {
        return String.format(
                "Overall match score: %.1f%% | Matched skills: %d | Critical gaps: %d | Secondary gaps: %d",
                overallScore,
                matchedSkills.size(),
                criticalGaps.size(),
                secondaryGaps.size()
        );
    }
}
