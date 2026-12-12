package com.example.skillgap.recommender;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationService {

    private static final Map<String, Map<String, String>> RESOURCE_MAP = createResourceMap();

    private static Map<String, Map<String, String>> createResourceMap() {
        Map<String, Map<String, String>> map = new LinkedHashMap<>();
        map.put("PyTorch", Map.of("resource", "Deep Learning with PyTorch (Official Docs & PyTorch for Deep Learning Course on FreeCodeCamp)", "project", "Build an image classification or text classification model from scratch", "timeframe", "2-3 weeks"));
        map.put("TensorFlow", Map.of("resource", "TensorFlow Developer Certificate Course (Coursera) & Official TF Tutorials", "project", "Implement CNN and RNN models for tabular and image datasets", "timeframe", "2-3 weeks"));
        map.put("Large Language Models", Map.of("resource", "DeepLearning.AI Generative AI with LLMs & Hugging Face NLP Course", "project", "Fine-tune an open-source model (Llama-3 / Mistral) using QLoRA", "timeframe", "3-4 weeks"));
        map.put("Retrieval-Augmented Generation", Map.of("resource", "LangChain & LlamaIndex Official Documentation & RAG Bootcamp", "project", "Build a Document QA chatbot using ChromaDB/Pinecone and OpenAI/Llama-3", "timeframe", "2 weeks"));
        map.put("LangChain", Map.of("resource", "LangChain for LLM Application Development (DeepLearning.AI)", "project", "Develop a multi-tool autonomous AI agent", "timeframe", "1-2 weeks"));
        map.put("React", Map.of("resource", "React Official Docs (react.dev) & Modern React with Redux (Udemy)", "project", "Build a responsive dashboard web application consuming REST APIs", "timeframe", "2-3 weeks"));
        map.put("TypeScript", Map.of("resource", "TypeScript Handbook & Total TypeScript by Matt Pocock", "project", "Migrate a JavaScript project to strict TypeScript", "timeframe", "1 week"));
        map.put("FastAPI", Map.of("resource", "FastAPI Official Documentation & TestDriven.io FastAPI Crash Course", "project", "Build asynchronous RESTful APIs with Pydantic validation and OAuth2", "timeframe", "1 week"));
        map.put("Docker", Map.of("resource", "Docker Mastery on Udemy & Official Docker Getting Started Guide", "project", "Containerize a multi-container full-stack web app with Docker Compose", "timeframe", "1-2 weeks"));
        map.put("Kubernetes", Map.of("resource", "CKA Certification Prep Course & Kubernetes Basics Guide", "project", "Deploy and scale microservices on Minikube with Helm charts", "timeframe", "3-4 weeks"));
        map.put("PostgreSQL", Map.of("resource", "SQL & PostgreSQL for Beginners (Udemy) & Postgres Official Docs", "project", "Design a normalized database schema with complex queries & indexes", "timeframe", "1-2 weeks"));
        map.put("MLOps", Map.of("resource", "Made With ML (madewithml.com) & Full Stack Deep Learning", "project", "Set up an ML pipeline with MLflow tracking, DVC, and automated CI/CD deployment", "timeframe", "3-4 weeks"));
        map.put("AWS", Map.of("resource", "AWS Certified Solutions Architect Course & AWS Free Tier Hands-on", "project", "Deploy a serverless app using S3, Lambda, API Gateway, and DynamoDB", "timeframe", "3 weeks"));
        map.put("Tailwind CSS", Map.of("resource", "Tailwind CSS Official Docs & Tailwind Labs YouTube Channel", "project", "Style a modern responsive landing page with custom theme tokens", "timeframe", "3-5 days"));
        map.put("Redis", Map.of("resource", "Redis University & Redis Developer Hub", "project", "Implement caching and rate-limiting for a web application", "timeframe", "1 week"));
        map.put("System Design", Map.of("resource", "Grokking the System Design Interview & System Design Primer (GitHub)", "project", "Architect a high-availability URL shortener or chat system diagram", "timeframe", "3-4 weeks"));
        map.put("CI/CD", Map.of("resource", "GitHub Actions Official Docs & DevOps CI/CD Pipelines Guide", "project", "Create a workflow to test, build, and deploy container images automatically", "timeframe", "1 week"));
        return map;
    }

    private static final Map<String, String> DEFAULT_RESOURCE = Map.of(
            "resource", "Interactive tutorial on Coursera / Udemy / Official Documentation",
            "project", "Build a hands-on proof-of-concept project applying this skill",
            "timeframe", "1-2 weeks"
    );

    public Map<String, String> parseJdSections(String jdText) {
        Map<String, String> result = new LinkedHashMap<>();
        if (jdText == null || jdText.isBlank()) {
            result.put("requirements", "");
            result.put("nice_to_have", "");
            return result;
        }

        String lower = jdText.toLowerCase();
        String[] keywords = {"nice to have", "nice-to-have", "preferred", "plus", "bonus", "optional"};
        int splitIndex = -1;
        for (String keyword : keywords) {
            int idx = lower.indexOf(keyword);
            if (idx != -1) {
                splitIndex = idx;
                break;
            }
        }

        if (splitIndex != -1) {
            result.put("requirements", jdText.substring(0, splitIndex));
            result.put("nice_to_have", jdText.substring(splitIndex));
        } else {
            result.put("requirements", jdText);
            result.put("nice_to_have", "");
        }
        return result;
    }

    public Map<String, List<Map<String, Object>>> categorizeGaps(Map<String, Object> matchResults, String jdText) {
        Map<String, Object> skillScores = (Map<String, Object>) matchResults.getOrDefault("skill_scores", Map.of());
        Map<String, String> jdSections = parseJdSections(jdText);
        String niceText = jdSections.getOrDefault("nice_to_have", "").toLowerCase();

        List<Map<String, Object>> matchedSkills = new ArrayList<>();
        List<Map<String, Object>> criticalGaps = new ArrayList<>();
        List<Map<String, Object>> secondaryGaps = new ArrayList<>();

        for (Map.Entry<String, Object> entry : skillScores.entrySet()) {
            Map<String, Object> info = (Map<String, Object>) entry.getValue();
            double sim = ((Number) info.getOrDefault("similarity", 0.0)).doubleValue();
            String bestMatch = String.valueOf(info.getOrDefault("best_student_match", "None"));
            String category = String.valueOf(info.getOrDefault("category", "General"));
            String skillName = entry.getKey();
            boolean niceToHave = niceText.contains(skillName.toLowerCase()) || category.toLowerCase().contains("nice") || category.toLowerCase().contains("soft");

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("skill", skillName);
            item.put("category", category);
            item.put("best_match", bestMatch);
            item.put("similarity", round(sim));
            item.put("status", "");

            if (sim >= 0.6) {
                item.put("status", "Matched");
                matchedSkills.add(item);
            } else if (niceToHave || (sim >= 0.4 && sim < 0.6)) {
                item.put("status", "Secondary Gap");
                secondaryGaps.add(item);
            } else {
                item.put("status", "Critical Gap");
                criticalGaps.add(item);
            }
        }

        matchedSkills.sort((a, b) -> Double.compare(((Number) b.get("similarity")).doubleValue(), ((Number) a.get("similarity")).doubleValue()));
        criticalGaps.sort((a, b) -> Double.compare(((Number) a.get("similarity")).doubleValue(), ((Number) b.get("similarity")).doubleValue()));
        secondaryGaps.sort((a, b) -> Double.compare(((Number) a.get("similarity")).doubleValue(), ((Number) b.get("similarity")).doubleValue()));

        Map<String, List<Map<String, Object>>> result = new LinkedHashMap<>();
        result.put("matched_skills", matchedSkills);
        result.put("critical_gaps", criticalGaps);
        result.put("secondary_gaps", secondaryGaps);
        return result;
    }

    public List<Map<String, Object>> generateRoadmap(List<Map<String, Object>> criticalGaps, List<Map<String, Object>> secondaryGaps) {
        List<Map<String, Object>> roadmap = new ArrayList<>();
        List<Map<String, Object>> all = new ArrayList<>();
        for (Map<String, Object> item : criticalGaps) {
            Map<String, Object> record = new LinkedHashMap<>(item);
            record.put("priority", "Critical");
            all.add(record);
        }
        for (Map<String, Object> item : secondaryGaps) {
            Map<String, Object> record = new LinkedHashMap<>(item);
            record.put("priority", "Secondary");
            all.add(record);
        }

        for (Map<String, Object> item : all) {
            String skillName = String.valueOf(item.getOrDefault("skill", "Unknown"));
            Map<String, String> rec = RESOURCE_MAP.getOrDefault(skillName, DEFAULT_RESOURCE);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("priority", String.valueOf(item.getOrDefault("priority", "Critical")));
            row.put("skill", skillName);
            row.put("similarity_score", String.format("%.2f", ((Number) item.getOrDefault("similarity", 0.0)).doubleValue()));
            row.put("resource", rec.get("resource"));
            row.put("recommended_project", rec.get("project"));
            row.put("timeframe", rec.get("timeframe"));
            roadmap.add(row);
        }
        return roadmap;
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
