package io.github.com.naivebayes.service;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.com.naivebayes.dto.SpeciesProbability;
import io.github.com.naivebayes.entity.Flower;

public class NaiveBayes {
    double[][] averages;
    double[][] standardDeviations;

    public NaiveBayes() {
    }

    public static final Map<Integer, String> FLOWER_LABELS = Map.of(
            0, "Iris setosa",
            1, "Iris versicolor",
            2, "Iris virginica");

    /**
     * Calculate the mean and standard deviation of every feature per class.
     */
    public void fit(double[][] X, int[] y) {
        Map<Integer, Integer> classCounts = countClasses(y);
        averages = calculateAverages(X, y, classCounts);
        standardDeviations = calculateStandardDeviations(X, y, averages, classCounts);

    }

    private double[][] calculateAverages(double[][] X, int[] y, Map<Integer, Integer> classCounts) {
        // sum every feature
        double[][] featureSums = new double[classCounts.size()][X[0].length];
        for (int i = 0; i < X.length; i++) {
            for (int j = 0; j < X[i].length; j++) {
                featureSums[y[i]][j] += X[i][j];
            }
        }

        double[][] averages = new double[classCounts.size()][X[0].length];

        for (Map.Entry<Integer, Integer> entry : classCounts.entrySet()) {
            int classNumber = entry.getKey();
            int classCount = entry.getValue();

            double[] classFeatureSums = featureSums[classNumber];
            double[] classAverages = new double[featureSums.length];

            for (int i = 0; i < featureSums.length; i++) {
                double sum = classFeatureSums[i];
                double average = sum / classCount;
                classAverages[i] = average;
            }

            averages[classNumber] = classAverages;
        }

        return averages;
    }

    private double[][] calculateStandardDeviations(double[][] X, int[] y, double[][] averages,
            Map<Integer, Integer> classCounts) {

        // sum squared deviations
        double[][] squaredDeviationSums = new double[averages.length][averages[0].length];
        for (int i = 0; i < X.length; i++) {
            int classNumber = y[i];

            for (int j = 0; j < X[i].length; j++) {
                double squaredDeviation = Math.pow(X[i][j] - averages[classNumber][j], 2);
                squaredDeviationSums[classNumber][j] += squaredDeviation;
            }
        }

        // standard deviation for each class and feature
        double[][] standardDeviations = new double[squaredDeviationSums.length][squaredDeviationSums[0].length];

        for (Map.Entry<Integer, Integer> entry : classCounts.entrySet()) {
            int classNumber = entry.getKey();
            int classCount = entry.getValue();

            double[] classSquaredDeviationSums = squaredDeviationSums[classNumber];
            double[] classStandardDeviations = new double[classSquaredDeviationSums.length];

            for (int i = 0; i < classSquaredDeviationSums.length; i++) {
                double variance = classSquaredDeviationSums[i] / classCount;
                double standardDeviation = Math.sqrt(variance);
                classStandardDeviations[i] = standardDeviation;
            }

            standardDeviations[classNumber] = classStandardDeviations;
        }

        return standardDeviations;
    }

    private Map<Integer, Integer> countClasses(int[] y) {
        Map<Integer, Integer> classCounts = new HashMap<>();
        for (int classNumber : y) {
            classCounts.putIfAbsent(classNumber, 0);
            classCounts.put(classNumber, classCounts.get(classNumber) + 1);
        }
        return classCounts;
    }

    /**
     * Look at the training data and compare with the inputs. Then find the training
     * data that is most similar to the input.
     */
    public int[] predict(double[][] X) {
        return null;
    }

    public String identifyFlower(List<Flower> flowerData, Flower unidentifiedFlower) {
        double previousProb = 0.33;

        List<Flower> irisVersicolorData = flowerData.stream().filter(f -> f.species().equals("Iris-versicolor"))
                .toList();
        if (irisVersicolorData.size() < 1) {
            throw new IllegalStateException("Iris versicolor data not found");
        }

        List<Flower> irisVirginicaData = flowerData.stream().filter(f -> f.species().equals("Iris-virginica")).toList();
        if (irisVirginicaData.size() < 1) {
            throw new IllegalStateException("Iris virginica data not found");
        }

        List<Flower> irisSetosaData = flowerData.stream().filter(f -> f.species().equals("Iris-setosa")).toList();
        if (irisSetosaData.size() < 1) {
            throw new IllegalStateException("Iris setosa data not found");
        }

        List<SpeciesProbability> probabilities = new ArrayList<>();
        probabilities.add(flowerProbability(irisSetosaData, unidentifiedFlower, previousProb));
        probabilities.add(flowerProbability(irisVersicolorData, unidentifiedFlower, previousProb));
        probabilities.add(flowerProbability(irisVirginicaData, unidentifiedFlower, previousProb));

        probabilities.sort(Comparator.comparingDouble(SpeciesProbability::probability).reversed());

        return probabilities.get(0).species();
    }

    private SpeciesProbability flowerProbability(List<Flower> flowerData, Flower unidentifiedFlower,
            double previousProb) {
        List<Flower> sepalLengthMatches = flowerData.stream()
                .filter(f -> f.sepalLength() == unidentifiedFlower.sepalLength()).toList();
        List<Flower> sepalWidthMatches = flowerData.stream()
                .filter(f -> f.sepalWidth() == unidentifiedFlower.sepalWidth()).toList();
        List<Flower> petalLengthMatches = flowerData.stream()
                .filter(f -> f.petalLength() == unidentifiedFlower.petalLength()).toList();
        List<Flower> petalWidthMatches = flowerData.stream()
                .filter(f -> f.petalWidth() == unidentifiedFlower.petalWidth()).toList();

        double sepalLengthProb = (double) sepalLengthMatches.size() / flowerData.size();
        double sepalWidthProb = (double) sepalWidthMatches.size() / flowerData.size();
        double petalLengthProb = (double) petalLengthMatches.size() / flowerData.size();
        double petalWidthProb = (double) petalWidthMatches.size() / flowerData.size();

        double probability = previousProb * sepalLengthProb * sepalWidthProb * petalLengthProb * petalWidthProb;

        return new SpeciesProbability(flowerData.get(0).species(), probability);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        DecimalFormat df = new DecimalFormat("#.##");

        builder.append("Averages");
        builder.append(System.lineSeparator());
        for (int i = 0; i < averages.length; i++) {
            builder.append("Class: " + FLOWER_LABELS.get(i));
            builder.append(System.lineSeparator());
            for (int j = 0; j < averages[i].length; j++) {
                double row = averages[i][j];
                builder.append(df.format(row));
                if (j < averages[i].length - 1) {
                    builder.append(", ");
                }
            }
            builder.append(System.lineSeparator());
            builder.append(System.lineSeparator());
        }

        builder.append("Standard Deviations");
        builder.append(System.lineSeparator());
        for (int i = 0; i < standardDeviations.length; i++) {
            builder.append("Class: " + FLOWER_LABELS.get(i));
            builder.append(System.lineSeparator());
            for (int j = 0; j < standardDeviations[i].length; j++) {
                double row = standardDeviations[i][j];
                builder.append(df.format(row));
                if (j < standardDeviations[i].length - 1) {
                    builder.append(", ");
                }
            }
            builder.append(System.lineSeparator());
            builder.append(System.lineSeparator());
        }

        return builder.toString();
    }
}
