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
    double[][] trainedData;

    public NaiveBayes() {
    }

    public static final Map<Integer, String> FLOWER_LABELS = Map.of(
            0, "Iris setosa",
            1, "Iris versicolor",
            2, "Iris virginica");

    /**
     * Calculate the average for every feature per class, and how much they vary.
     */
    public void fit(double[][] X, int[] y) {

        // sum every feature
        double[][] sums = new double[y.length][X[0].length];
        for (int i = 0; i < X.length; i++) {
            for (int j = 0; j < X[i].length; j++) {
                sums[y[i]][j] += X[i][j];
            }
        }

        // Map of class number and occurance count
        Map<Integer, Integer> count = new HashMap<>();
        for (int index : y) {
            count.putIfAbsent(index, 0);
            count.put(index, count.get(index) + 1);
        }

        double[][] averages = new double[count.size()][X[0].length];

        for (Map.Entry<Integer, Integer> entries : count.entrySet()) {
            int indexLabel = entries.getKey();
            int classCount = entries.getValue();

            double[] featureSums = sums[indexLabel];
            double[] featuresAverage = new double[featureSums.length];

            for (int i = 0; i < featureSums.length; i++) {
                double sum = featureSums[i];
                double average = sum / classCount;
                featuresAverage[i] = average;
            }

            averages[indexLabel] = featuresAverage;
        }

        trainedData = averages;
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

        for (int i = 0; i < trainedData.length; i++) {
            builder.append("Class: " + FLOWER_LABELS.get(i));
            builder.append(System.lineSeparator());
            for (int j = 0; j < trainedData[i].length; j++) {
                double row = trainedData[i][j];
                builder.append(df.format(row));
                if (j < trainedData[i].length - 1) {
                    builder.append(", ");
                }
            }
            builder.append(System.lineSeparator());
            builder.append(System.lineSeparator());
        }

        return builder.toString();
    }
}
