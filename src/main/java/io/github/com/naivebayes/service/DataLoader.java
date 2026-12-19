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
    private final List<Flower> flowerData;
    private final List<Banknote> banknoteData;

    public DataLoader() throws IOException {
        flowerData = loadFlowerData("/data/iris/iris.csv");
        banknoteData = loadBanknoteData("/data/banknote/banknote_authentication.csv");
    }

    private List<Flower> loadFlowerData(String path) throws IOException {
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

    public List<Banknote> getBanknoteData() {
        return List.copyOf(banknoteData);
    }

    public List<Flower> getFlowerData() {
        return List.copyOf(flowerData);
    }
}
