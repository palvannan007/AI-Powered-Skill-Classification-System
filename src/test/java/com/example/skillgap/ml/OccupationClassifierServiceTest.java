package com.example.skillgap.ml;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OccupationClassifierServiceTest {

    @TempDir
    Path tempDirectory;

    @Test
    void trainsAndPredictsFromLabeledResumeCorpus() throws Exception {
        Path dataset = tempDirectory.resolve("resumes.csv");
        Files.writeString(dataset, """
                id ::: occupations ::: resume_text
                1 ::: Data Science ::: python pandas machine learning analytics occupation
                2 ::: Data Science ::: python model training data analytics
                3 ::: Software Engineering ::: java spring backend compiler
                4 ::: Software Engineering ::: java spring api backend development
                """, StandardCharsets.UTF_8);

        OccupationClassifierService classifier = new OccupationClassifierService(dataset.toString());
        classifier.trainModel();

        assertEquals("ready", classifier.getMetrics().status());
        assertEquals(4, classifier.getMetrics().trainingExamples());
        assertEquals(2, classifier.getMetrics().categories());
        assertTrue(classifier.getMetrics().validationExamples() > 0);
        assertEquals("Data Science", classifier.predict("python pandas machine learning").orElseThrow().category());
    }
}