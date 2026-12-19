package io.github.com.naivebayes.entity;

public record Banknote(double variance, double skewness, double curtosis, double entropy, int classing) {
}
