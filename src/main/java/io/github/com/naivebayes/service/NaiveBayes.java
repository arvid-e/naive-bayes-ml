package io.github.com.naivebayes.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import io.github.com.naivebayes.dto.SpeciesProbability;
import io.github.com.naivebayes.entity.Banknote;
import io.github.com.naivebayes.entity.Flower;

public class NaiveBayes {
    List<Flower> flowerData;
    List<Banknote> banknoteData;

    public NaiveBayes(List<Flower> flowerData, List<Banknote> banknoteData) {
        this.flowerData = flowerData;
        this.banknoteData = banknoteData;

        if (flowerData.size() < 1) {
            throw new IllegalArgumentException("Flower data is empty");
        }
    }
    
    public String identifyFlower(Flower unidentifiedFlower) {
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
}
