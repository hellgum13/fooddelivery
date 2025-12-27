package com.example.fooddelivery.utils;

import java.util.List;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public class MathUtils {

    // Среднее значение
    public static double average(List<Double> values) {
        if (values == null || values.isEmpty()) return 0.0;
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    // Взвешенное среднее (для аналитики)
    public static double weightedAverage(List<Double> values, List<Double> weights) {
        if (values == null || weights == null || values.size() != weights.size()) {
            throw new IllegalArgumentException("Списки значений и весов должны быть одинаковой длины");
        }
        double sum = 0.0, weightSum = 0.0;
        for (int i = 0; i < values.size(); i++) {
            sum += values.get(i) * weights.get(i);
            weightSum += weights.get(i);
        }
        return weightSum > 0 ? sum / weightSum : 0.0;
    }

    // Линейная регрессия (упрощённая): y = a + bx
    public static double[] linearRegression(List<Double> x, List<Double> y) {
        if (x.size() != y.size() || x.size() < 2) {
            throw new IllegalArgumentException("Требуется хотя бы 2 пары данных");
        }
        double n = x.size();
        double sumX = x.stream().mapToDouble(Double::doubleValue).sum();
        double sumY = y.stream().mapToDouble(Double::doubleValue).sum();
        double sumXY = IntStream.range(0, x.size()).mapToDouble(i -> x.get(i) * y.get(i)).sum();
        double sumX2 = x.stream().mapToDouble(v -> v * v).sum();

        double b = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double a = (sumY - b * sumX) / n;

        return new double[]{a, b}; // [intercept, slope]
    }

    // Кластеризация по порогам (упрощённо)
    public static int clusterByThreshold(double value, double low, double high) {
        if (value < low) return 0;   // низкий
        if (value > high) return 2;  // высокий
        return 1;                    // средний
    }
}