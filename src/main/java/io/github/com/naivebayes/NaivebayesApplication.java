package io.github.com.naivebayes;

import java.io.IOException;

import io.github.com.naivebayes.service.DataLoader;
import io.github.com.naivebayes.service.NaiveBayes;

public class NaivebayesApplication {

    public static void main(String[] args) throws IOException {
        DataLoader loader = new DataLoader();
        double[][] flowerData = loader.getFlowerData();
        double[][] banknoteData = loader.getBanknoteData();

        int[] flowerLabels = loader.getFlowerLabels();
        int[] banknoteLabels = loader.getBanknoteLabels();

        NaiveBayes naiveBayes = new NaiveBayes();

        naiveBayes.fit(flowerData, flowerLabels);
        String trainedData = naiveBayes.toString();
        System.out.println(trainedData);
    }
}
