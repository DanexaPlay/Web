package lab4.storage;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.ArrayList;
import java.time.Instant;
import lab4.model.PointResult;

@Component
public class PointStorage {
    private final List<PointResult> history = new CopyOnWriteArrayList<>();;
    private Instant lastClearTime = null;

    public void add(PointResult result) {
        history.add(result);
    }

    public List<PointResult> getAll() {
        return new ArrayList<>(history);
    }

    public void clear() {
        history.clear();
    }

    public Instant getLastClearTime() {
        return lastClearTime;
    }
}
