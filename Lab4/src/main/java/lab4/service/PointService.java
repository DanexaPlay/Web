package lab4.service;

import lab4.controller.StatisticsController;

import java.time.Instant;

import org.springframework.stereotype.Service;

import lab4.model.PointResult;
import lab4.storage.PointStorage;

@Service
public class PointService {
    private final StatisticsController statisticsController;
    private final PointStorage storage;

    public PointService(PointStorage pointStorage, StatisticsController statisticsController) {
        this.storage = pointStorage;
        this.statisticsController = statisticsController;
    }

    private boolean check(double x, double y, double r) {
    boolean triangle = x >= 0 && y >= 0 && x + y <= r / 2;
    boolean circle = x <= 0 && y <= 0 && x * x + y * y <= r * r / 4;
    boolean square = x >= 0 && x <= r && y <= 0 && y >= -r;

    return triangle || circle || square;
}

    public PointResult checkPoint(double x, double y, double r) {
        if (!validate(x, y, r)) {
            throw new IllegalArgumentException("Некорректные параметры точки");
        }
        long start = System.nanoTime();
        boolean checkRes = check(x, y, r);
        long finish = Instant.now().getEpochSecond();
        double time = (System.nanoTime() - start) / 1_000_000.0;
        PointResult result = new PointResult(x, y, r, checkRes, finish, time);
        storage.add(result);
        return result;
    }

    private boolean validate(double x, double y, double r) {
    if (!Double.isFinite(x) ||
        !Double.isFinite(y) ||
        !Double.isFinite(r)) {
        return false;
    }

    return r == 1 || r == 1.5 || r == 2 || r == 2.5 || r == 3;
}
}
