package com.example.skillgap.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "evaluations")
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private double matchScore;

    @Column(nullable = false)
    private int criticalGaps;

    @Column(nullable = false)
    private int secondaryGaps;

    @Column(nullable = false)
    private int matchedSkills;

    @Column(nullable = false)
    private String jdHash;

    @Column(length = 2000)
    private String reportSummary;

    private String predictedOccupation;

    private Double occupationConfidence;

    public Evaluation() {
    }

    public Evaluation(LocalDateTime timestamp, double matchScore, int criticalGaps, int secondaryGaps,
                     int matchedSkills, String jdHash, String reportSummary,
                     String predictedOccupation, Double occupationConfidence) {
        this.timestamp = timestamp;
        this.matchScore = matchScore;
        this.criticalGaps = criticalGaps;
        this.secondaryGaps = secondaryGaps;
        this.matchedSkills = matchedSkills;
        this.jdHash = jdHash;
        this.reportSummary = reportSummary;
        this.predictedOccupation = predictedOccupation;
        this.occupationConfidence = occupationConfidence;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(double matchScore) {
        this.matchScore = matchScore;
    }

    public int getCriticalGaps() {
        return criticalGaps;
    }

    public void setCriticalGaps(int criticalGaps) {
        this.criticalGaps = criticalGaps;
    }

    public int getSecondaryGaps() {
        return secondaryGaps;
    }

    public void setSecondaryGaps(int secondaryGaps) {
        this.secondaryGaps = secondaryGaps;
    }

    public int getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(int matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public String getJdHash() {
        return jdHash;
    }

    public void setJdHash(String jdHash) {
        this.jdHash = jdHash;
    }

    public String getReportSummary() {
        return reportSummary;
    }

    public void setReportSummary(String reportSummary) {
        this.reportSummary = reportSummary;
    }

    public String getPredictedOccupation() {
        return predictedOccupation;
    }

    public void setPredictedOccupation(String predictedOccupation) {
        this.predictedOccupation = predictedOccupation;
    }

    public Double getOccupationConfidence() {
        return occupationConfidence;
    }

    public void setOccupationConfidence(Double occupationConfidence) {
        this.occupationConfidence = occupationConfidence;
    }
}
