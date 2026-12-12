package com.example.skillgap.ml;

import com.example.skillgap.dto.MlModelMetrics;
import com.example.skillgap.dto.OccupationPrediction;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import weka.classifiers.bayes.NaiveBayesMultinomial;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.StringToWordVector;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.TreeSet;

@Service
public class OccupationClassifierService {

    private static final String ALGORITHM = "TF-IDF + Multinomial Naive Bayes";
    private static final int RANDOM_SEED = 42;
    private static final double VALIDATION_FRACTION = 0.2;

    private final Path datasetPath;
    private volatile TrainedModel trainedModel;
    private volatile MlModelMetrics metrics = new MlModelMetrics(
            "unavailable", ALGORITHM, 0, 0, 0, 0.0, 0.0, "Model has not been trained."
    );

    public OccupationClassifierService(
            @Value("${app.ml.dataset-path:../Code/data/raw/resumes_corpus.csv}") String datasetPath
    ) {
        this.datasetPath = Path.of(datasetPath);
    }

    @PostConstruct
    public void trainModel() {
        try {
            List<ResumeRecord> records = loadRecords();
            TreeSet<String> categorySet = new TreeSet<>();
            records.forEach(record -> categorySet.add(record.category()));
            if (records.size() < 4 || categorySet.size() < 2) {
                throw new IllegalArgumentException("Training data needs at least four resumes across two categories.");
            }

            List<String> categories = new ArrayList<>(categorySet);
            Split split = stratifiedSplit(records);
            EvaluationResult evaluation = evaluate(split.training(), split.validation(), categories);
            trainedModel = fit(records, categories);
            metrics = new MlModelMetrics(
                    "ready", ALGORITHM, records.size(), categories.size(), split.validation().size(),
                    evaluation.accuracy(), evaluation.macroF1(), ""
            );
        } catch (Exception exception) {
            trainedModel = null;
            metrics = new MlModelMetrics(
                    "unavailable", ALGORITHM, 0, 0, 0, 0.0, 0.0,
                    "Model could not be trained: " + exception.getMessage()
            );
        }
    }

    public MlModelMetrics getMetrics() {
        return metrics;
    }

    public synchronized Optional<OccupationPrediction> predict(String text) {
        TrainedModel model = trainedModel;
        if (model == null || text == null || text.isBlank()) {
            return Optional.empty();
        }

        try {
            Instances input = createDatasetHeader(model.categories());
            Instance instance = new DenseInstance(2);
            instance.setDataset(input);
            instance.setValue(0, input.attribute(0).addStringValue(text));
            instance.setMissing(1);
            input.add(instance);

            Instances vectorized = Filter.useFilter(input, model.vectorizer());
            double[] probabilities = model.classifier().distributionForInstance(vectorized.instance(0));
            int bestIndex = 0;
            for (int index = 1; index < probabilities.length; index++) {
                if (probabilities[index] > probabilities[bestIndex]) {
                    bestIndex = index;
                }
            }
            return Optional.of(new OccupationPrediction(model.categories().get(bestIndex), probabilities[bestIndex]));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to classify the supplied resume text.", exception);
        }
    }

    private List<ResumeRecord> loadRecords() throws Exception {
        List<ResumeRecord> records = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(datasetPath, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    if (line.toLowerCase().startsWith("id ::: occupations :::")) {
                        continue;
                    }
                }
                if (line.isBlank()) {
                    continue;
                }

                String[] columns = line.split("\\s*:::\\s*", 3);
                if (columns.length == 3 && !columns[1].isBlank() && !columns[2].isBlank()) {
                    records.add(new ResumeRecord(columns[1].trim(), columns[2].trim()));
                }
            }
        }
        return records;
    }

    private Split stratifiedSplit(List<ResumeRecord> records) {
        Map<String, List<ResumeRecord>> recordsByCategory = new LinkedHashMap<>();
        for (ResumeRecord record : records) {
            recordsByCategory.computeIfAbsent(record.category(), ignored -> new ArrayList<>()).add(record);
        }

        List<ResumeRecord> training = new ArrayList<>();
        List<ResumeRecord> validation = new ArrayList<>();
        Random random = new Random(RANDOM_SEED);
        for (List<ResumeRecord> categoryRecords : recordsByCategory.values()) {
            Collections.shuffle(categoryRecords, random);
            int validationCount = categoryRecords.size() > 1
                    ? Math.max(1, (int) Math.round(categoryRecords.size() * VALIDATION_FRACTION))
                    : 0;
            validationCount = Math.min(validationCount, categoryRecords.size() - 1);
            validation.addAll(categoryRecords.subList(0, validationCount));
            training.addAll(categoryRecords.subList(validationCount, categoryRecords.size()));
        }
        return new Split(training, validation);
    }

    private EvaluationResult evaluate(
            List<ResumeRecord> training,
            List<ResumeRecord> validation,
            List<String> categories
    ) throws Exception {
        if (validation.isEmpty()) {
            return new EvaluationResult(0.0, 0.0);
        }

        TrainedModel model = fit(training, categories);
        Instances validationInstances = toInstances(validation, categories);
        Instances vectorizedValidation = Filter.useFilter(validationInstances, model.vectorizer());
        int[][] confusion = new int[categories.size()][categories.size()];
        int correct = 0;
        for (Instance instance : vectorizedValidation) {
            int actual = (int) instance.classValue();
            int predicted = (int) model.classifier().classifyInstance(instance);
            confusion[actual][predicted]++;
            if (actual == predicted) {
                correct++;
            }
        }

        double macroF1 = 0.0;
        int representedCategories = 0;
        for (int categoryIndex = 0; categoryIndex < categories.size(); categoryIndex++) {
            int truePositive = confusion[categoryIndex][categoryIndex];
            int falsePositive = 0;
            int falseNegative = 0;
            for (int otherIndex = 0; otherIndex < categories.size(); otherIndex++) {
                if (otherIndex != categoryIndex) {
                    falsePositive += confusion[otherIndex][categoryIndex];
                    falseNegative += confusion[categoryIndex][otherIndex];
                }
            }
            if (truePositive + falseNegative > 0) {
                double precision = truePositive + falsePositive == 0
                        ? 0.0 : truePositive / (double) (truePositive + falsePositive);
                double recall = truePositive / (double) (truePositive + falseNegative);
                macroF1 += precision + recall == 0.0 ? 0.0 : 2.0 * precision * recall / (precision + recall);
                representedCategories++;
            }
        }
        double accuracy = correct / (double) vectorizedValidation.numInstances();
        return new EvaluationResult(accuracy, representedCategories == 0 ? 0.0 : macroF1 / representedCategories);
    }

    private TrainedModel fit(List<ResumeRecord> records, List<String> categories) throws Exception {
        Instances rawData = toInstances(records, categories);
        StringToWordVector vectorizer = new StringToWordVector();
        vectorizer.setAttributeIndices("first");
        vectorizer.setAttributeNamePrefix("tfidf_");
        vectorizer.setLowerCaseTokens(true);
        vectorizer.setTFTransform(true);
        vectorizer.setIDFTransform(true);
        vectorizer.setOutputWordCounts(true);
        vectorizer.setWordsToKeep(5000);
        vectorizer.setInputFormat(rawData);

        Instances vectorizedData = Filter.useFilter(rawData, vectorizer);
        NaiveBayesMultinomial classifier = new NaiveBayesMultinomial();
        classifier.buildClassifier(vectorizedData);
        return new TrainedModel(classifier, vectorizer, List.copyOf(categories));
    }

    private Instances toInstances(List<ResumeRecord> records, List<String> categories) {
        Instances dataset = createDatasetHeader(categories);
        for (ResumeRecord record : records) {
            Instance instance = new DenseInstance(2);
            instance.setDataset(dataset);
            instance.setValue(0, dataset.attribute(0).addStringValue(record.text()));
            instance.setValue(1, record.category());
            dataset.add(instance);
        }
        return dataset;
    }

    private Instances createDatasetHeader(List<String> categories) {
        ArrayList<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("resume_text", (ArrayList<String>) null));
        attributes.add(new Attribute("occupation", new ArrayList<>(categories)));
        Instances dataset = new Instances("resume_occupations", attributes, 0);
        dataset.setClassIndex(1);
        return dataset;
    }

    private record ResumeRecord(String category, String text) {
    }

    private record Split(List<ResumeRecord> training, List<ResumeRecord> validation) {
    }

    private record EvaluationResult(double accuracy, double macroF1) {
    }

    private record TrainedModel(
            NaiveBayesMultinomial classifier,
            StringToWordVector vectorizer,
            List<String> categories
    ) {
    }
}