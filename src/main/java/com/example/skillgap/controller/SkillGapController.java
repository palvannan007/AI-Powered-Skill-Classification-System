package com.example.skillgap.controller;

import com.example.skillgap.dto.AnalysisRequest;
import com.example.skillgap.dto.AnalysisResponse;
import com.example.skillgap.dto.MlModelMetrics;
import com.example.skillgap.ml.OccupationClassifierService;
import com.example.skillgap.model.Evaluation;
import com.example.skillgap.repository.EvaluationRepository;
import com.example.skillgap.service.SkillGapAnalysisService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SkillGapController {

    private final SkillGapAnalysisService analysisService;
    private final EvaluationRepository evaluationRepository;
    private final OccupationClassifierService occupationClassifierService;

    public SkillGapController(SkillGapAnalysisService analysisService,
                              EvaluationRepository evaluationRepository,
                              OccupationClassifierService occupationClassifierService) {
        this.analysisService = analysisService;
        this.evaluationRepository = evaluationRepository;
        this.occupationClassifierService = occupationClassifierService;
    }

    @PostMapping("/skill-gap/analyze")
    public ResponseEntity<AnalysisResponse> analyze(@Valid @RequestBody AnalysisRequest request) {
        return ResponseEntity.ok(analysisService.analyze(request));
    }

    @PostMapping("/resume/analyze")
    public ResponseEntity<AnalysisResponse> analyzeResume(@Valid @RequestBody AnalysisRequest request) {
        return ResponseEntity.ok(analysisService.analyze(request));
    }

    @PostMapping("/job/analyze")
    public ResponseEntity<AnalysisResponse> analyzeJob(@Valid @RequestBody AnalysisRequest request) {
        return ResponseEntity.ok(analysisService.analyze(request));
    }

    @GetMapping("/ml/status")
    public ResponseEntity<MlModelMetrics> getModelStatus() {
        return ResponseEntity.ok(occupationClassifierService.getMetrics());
    }

    @GetMapping("/evaluations")
    public ResponseEntity<List<Evaluation>> getEvaluations() {
        return ResponseEntity.ok(evaluationRepository.findAll());
    }

    @GetMapping("/evaluations/{id}")
    public ResponseEntity<Evaluation> getEvaluationById(@PathVariable Long id) {
        return evaluationRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
