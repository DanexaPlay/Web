package lab3;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "point_results")
public class PointResult {
    private double x;
    private double y;
    private double r;
    private boolean hit;
    private long timestamp;
    private double executionTime;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    public PointResult(double x, double y, double r, boolean hit, long timestamp, double executionTime) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.timestamp = timestamp;
        this.executionTime = executionTime;
    }
    
    public PointResult() {}

    public double getX() { return x; }
    public double getY() { return y; }
    public double getR() { return r; }
    public boolean isHit() { return hit; }
    public long getTimestamp() { return timestamp; }
    public double getExecutionTime() { return executionTime; }
}
