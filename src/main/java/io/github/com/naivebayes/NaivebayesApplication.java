package io.github.com.naivebayes;

import java.io.IOException;
import java.util.List;

import io.github.com.naivebayes.entity.Banknote;
import io.github.com.naivebayes.entity.Flower;
import io.github.com.naivebayes.service.DataLoader;

public class NaivebayesApplication {

    public static void main(String[] args) throws IOException {
        DataLoader loader = new DataLoader();
        List<Flower> flowerData = loader.getFlowerData();
        List<Banknote> banknoteData = loader.getBanknoteData();
        System.out.println(flowerData);
        System.out.println("----------------------");
        System.out.println(banknoteData);
    }

}
