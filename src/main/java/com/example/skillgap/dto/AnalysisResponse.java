package com.example.skillgap.dto;

import java.util.List;
import java.util.Map;

public class AnalysisResponse {
    private double overallMatchScore;
    private List<Map<String, Object>> matchedSkills;
    private List<Map<String, Object>> criticalGaps;
    private List<Map<String, Object>> secondaryGaps;
    private List<Map<String, Object>> roadmap;
    private Map<String, Object> skillScores;
    private OccupationPrediction occupationPrediction;
    private MlModelMetrics mlModelMetrics;
    private String summary;

    public AnalysisResponse() {
    }

    public AnalysisResponse(double overallMatchScore,
                           List<Map<String, Object>> matchedSkills,
                           List<Map<String, Object>> criticalGaps,
                           List<Map<String, Object>> secondaryGaps,
                           List<Map<String, Object>> roadmap,
                           Map<String, Object> skillScores,
                           OccupationPrediction occupationPrediction,
                           MlModelMetrics mlModelMetrics,
                           String summary) {
        this.overallMatchScore = overallMatchScore;
        this.matchedSkills = matchedSkills;
        this.criticalGaps = criticalGaps;
        this.secondaryGaps = secondaryGaps;
        this.roadmap = roadmap;
        this.skillScores = skillScores;
        this.occupationPrediction = occupationPrediction;
        this.mlModelMetrics = mlModelMetrics;
        this.summary = summary;
    }

    public double getOverallMatchScore() {
        return overallMatchScore;
    }

    public void setOverallMatchScore(double overallMatchScore) {
        this.overallMatchScore = overallMatchScore;
    }

    public List<Map<String, Object>> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<Map<String, Object>> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public List<Map<String, Object>> getCriticalGaps() {
        return criticalGaps;
    }

    public void setCriticalGaps(List<Map<String, Object>> criticalGaps) {
        this.criticalGaps = criticalGaps;
    }

    public List<Map<String, Object>> getSecondaryGaps() {
        return secondaryGaps;
    }

    public void setSecondaryGaps(List<Map<String, Object>> secondaryGaps) {
        this.secondaryGaps = secondaryGaps;
    }

    public List<Map<String, Object>> getRoadmap() {
        return roadmap;
    }

    public void setRoadmap(List<Map<String, Object>> roadmap) {
        this.roadmap = roadmap;
    }

    public Map<String, Object> getSkillScores() {
        return skillScores;
    }

    public void setSkillScores(Map<String, Object> skillScores) {
        this.skillScores = skillScores;
    }

    public OccupationPrediction getOccupationPrediction() {
        return occupationPrediction;
    }

    public void setOccupationPrediction(OccupationPrediction occupationPrediction) {
        this.occupationPrediction = occupationPrediction;
    }

    public MlModelMetrics getMlModelMetrics() {
        return mlModelMetrics;
    }

    public void setMlModelMetrics(MlModelMetrics mlModelMetrics) {
        this.mlModelMetrics = mlModelMetrics;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
