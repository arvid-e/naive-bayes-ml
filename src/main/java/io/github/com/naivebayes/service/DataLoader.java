package io.github.com.naivebayes.service;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import io.github.com.naivebayes.entity.Banknote;
import io.github.com.naivebayes.entity.Flower;

public class DataLoader {
    private final double[][] flowerData;
    private final int[] flowerLabels;
    private final double[][] banknoteData;
    private final int[] banknoteLabels;

    public DataLoader() throws IOException {
        List<Flower> flowerList = loadFlowerList("/data/iris/iris.csv");
        flowerData = convertFlowerListToNestedArray(flowerList);
        flowerLabels = getFlowerLabels(flowerList);

        List<Banknote> banknoteList = loadBanknoteData("/data/banknote/banknote_authentication.csv");
        banknoteData = convertBanknoteListToNestedArray(banknoteList);
        banknoteLabels = getBanknoteLabels(banknoteList);
    }

    private int[] getFlowerLabels(List<Flower> flowerList) {
        int[] labels = new int[flowerList.size()];

        for (int i = 0; i < flowerList.size(); i++) {
            switch (flowerList.get(i).species()) {
                case "Iris-setosa":
                    labels[i] = 0;
                    break;
                case "Iris-versicolor":
                    labels[i] = 1;
                    break;
                case "Iris-virginica":
                    labels[i] = 2;
                    break;
            }
        }
        return labels;
    }

    private int[] getBanknoteLabels(List<Banknote> banknoteList) {
        int[] labels = new int[banknoteList.size()];

        for (int i = 0; i < banknoteList.size(); i++) {
            labels[i] = banknoteList.get(i).classing();
        }
        return labels;
    }

    private double[][] convertFlowerListToNestedArray(List<Flower> flowerDataList) {
        double[][] data = new double[150][4];

        for (int i = 0; i < flowerDataList.size(); i++) {
            Flower flower = flowerDataList.get(i);

            data[i][0] = flower.sepalLength();
            data[i][1] = flower.sepalWidth();
            data[i][2] = flower.petalLength();
            data[i][3] = flower.petalWidth();
        }

        return data;
    }

    private double[][] convertBanknoteListToNestedArray(List<Banknote> banknoteList) {
        double[][] data = new double[1372][4];

        for (int i = 0; i < banknoteList.size(); i++) {
            Banknote banknote = banknoteList.get(i);

            data[i][0] = banknote.variance();
            data[i][1] = banknote.skewness();
            data[i][2] = banknote.curtosis();
            data[i][3] = banknote.entropy();
        }

        return data;
    }

    private List<Flower> loadFlowerList(String path) throws IOException {
        List<String[]> rows = readRows(path);
        List<Flower> flowerData = new ArrayList<>();

        for (String[] row : rows) {
            double sepalLength = Double.valueOf(row[0]);
            double sepalWidth = Double.valueOf(row[1]);
            double petalLength = Double.valueOf(row[2]);
            double petalWidth = Double.valueOf(row[3]);
            String species = row[4];

            flowerData.add(new Flower(sepalLength, sepalWidth, petalLength, petalWidth, species));
        }

        return flowerData;
    }

    private List<Banknote> loadBanknoteData(String path) throws IOException {
        List<String[]> rows = readRows(path);
        List<Banknote> banknoteData = new ArrayList<>();

        for (String[] row : rows) {
            double variance = Double.valueOf(row[0]);
            double skewness = Double.valueOf(row[1]);
            double curtosis = Double.valueOf(row[2]);
            double entropy = Double.valueOf(row[3]);
            int classing = Integer.valueOf(row[4]);

            banknoteData.add(new Banknote(variance, skewness, curtosis, entropy, classing));
        }

        return banknoteData;
    }

    private List<String[]> readRows(String path) throws IOException {
        InputStream stream = DataLoader.class.getResourceAsStream(path);
        if (stream == null) {
            throw new FileNotFoundException("Resource not found: " + path);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            List<String[]> rows = reader.lines()
                    .skip(1)
                    .map(line -> line.split(","))
                    .toList();

            return rows;
        }
    }

    public double[][] getBanknoteData() {
        return banknoteData;
    }

    public double[][] getFlowerData() {
        return flowerData;
    }

    public int[] getFlowerLabels() {
        return flowerLabels;
    }

    public int[] getBanknoteLabels() {
        return banknoteLabels;
    }

}
