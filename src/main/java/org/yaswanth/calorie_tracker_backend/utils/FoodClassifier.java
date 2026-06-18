package org.yaswanth.calorie_tracker_backend.utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FoodClassifier {

    // Filter out broad/generic terms to find the most specific food item
    private static final Set<String> GENERIC_LABELS = new HashSet<>(Arrays.asList(
            "food", "ingredient", "cooking", "recipe", "staple food", "dish", "cuisine", "frozen dessert"
    ));

    public static class FoodAnalysisResult {
        public boolean isFood;
        public String specificLabel;
        public double confidence;

        @Override
        public String toString() {
            return "Is Food: " + isFood + " | Specific Label: " + specificLabel + " (Conf: " + confidence + ")";
        }
    }

    public static FoodAnalysisResult analyzeLabels(List<LabelResult> results, double threshold) {
        FoodAnalysisResult finalResult = new FoodAnalysisResult();
        finalResult.isFood = false;
        finalResult.specificLabel = "Unknown";
        finalResult.confidence = 0.0;

        for (LabelResult result : results) {
            String lowerLabel = result.getLabel().toLowerCase();
            double conf = result.getConfidence();

            // 1. Determine if the image contains food
            if ((lowerLabel.equals("food") || lowerLabel.equals("staple food")) && conf >= threshold) {
                finalResult.isFood = true;
            }

            // 2. Find the highest-confidence specific item name
            if (!GENERIC_LABELS.contains(lowerLabel) && conf >= threshold) {
                if (conf > finalResult.confidence) {
                    finalResult.confidence = conf;
                    finalResult.specificLabel = result.getLabel(); // keeps original casing
                }
            }
        }

        // Fallback: If it's confirmed food but no specific label cleared the threshold,
        // default to the top result.
        if (finalResult.isFood && finalResult.specificLabel.equals("Unknown") && !results.isEmpty()) {
            finalResult.specificLabel = results.getFirst().getLabel();
            finalResult.confidence = results.getFirst().getConfidence();
        }

        return finalResult;
    }
}
