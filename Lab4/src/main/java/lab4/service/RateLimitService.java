package lab4.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class RateLimitService {

    private static final int LIMIT = 5;

    private static final int MAX_CLIENTS = 4096;

    private static final long WINDOW =
            TimeUnit.SECONDS.toNanos(60);

    private final Map<String, Integer> requests =
            new HashMap<>();

    private long windowStart = System.nanoTime();

    public synchronized boolean allowRequest(String ip) {

        long now = System.nanoTime();

        if (now - windowStart >= WINDOW) {
            requests.clear();
            windowStart = now;
        }

        int count = requests.getOrDefault(ip, 0);

        if (count >= LIMIT) {
            return false;
        }

        if (!requests.containsKey(ip)
                && requests.size() >= MAX_CLIENTS) {
            return false;
        }

        requests.put(ip, count + 1);

        return true;
    }
}
