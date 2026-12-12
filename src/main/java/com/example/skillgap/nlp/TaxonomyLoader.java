package com.example.skillgap.nlp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class TaxonomyLoader {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private volatile Map<String, SkillEntry> skillMap;

    public Map<String, SkillEntry> load() {
        if (skillMap != null) {
            return skillMap;
        }

        synchronized (this) {
            if (skillMap == null) {
                try {
                    ClassPathResource resource = new ClassPathResource("data/skills_taxonomy.json");
                    InputStream inputStream = resource.getInputStream();
                    JsonNode root = objectMapper.readTree(inputStream);

                    Map<String, SkillEntry> map = new HashMap<>();
                    JsonNode skills = root.get("skills");
                    if (skills != null && skills.isArray()) {
                        for (JsonNode skillNode : skills) {
                            String canonicalName = skillNode.path("name").asText();
                            String category = skillNode.path("category").asText("General");
                            List<String> synonyms = new ArrayList<>();
                            if (skillNode.has("synonyms") && skillNode.get("synonyms").isArray()) {
                                for (JsonNode s : skillNode.get("synonyms")) {
                                    synonyms.add(s.asText());
                                }
                            }

                            SkillEntry entry = new SkillEntry(canonicalName, category, synonyms);
                            map.put(canonicalName.toLowerCase(), entry);
                            for (String synonym : synonyms) {
                                map.put(synonym.toLowerCase(), entry);
                            }
                        }
                    }
                    skillMap = map;
                } catch (Exception e) {
                    throw new IllegalStateException("Unable to load taxonomy data", e);
                }
            }
        }

        return skillMap;
    }

    public List<String> getSkillNames() {
        Set<String> names = new HashSet<>();
        for (SkillEntry entry : load().values()) {
            names.add(entry.getName());
        }
        return new ArrayList<>(names);
    }

    public static class SkillEntry {
        private final String name;
        private final String category;
        private final List<String> synonyms;

        public SkillEntry(String name, String category, List<String> synonyms) {
            this.name = name;
            this.category = category;
            this.synonyms = synonyms;
        }

        public String getName() {
            return name;
        }

        public String getCategory() {
            return category;
        }

        public List<String> getSynonyms() {
            return synonyms;
        }
    }
}
