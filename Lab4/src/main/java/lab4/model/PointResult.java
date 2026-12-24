package lab4.model;

public class PointResult {
    private double x;
    private double y;
    private double r;
    private boolean hit;
    private long timestamp;
    private double executionTime;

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
