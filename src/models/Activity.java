package models;
import java.util.*;
public class Activity {
    public String id, destinationId, name;
    public int cost, startTime, endTime;

    public Activity(String id, String destinationId, String name, int cost, int startTime, int endTime) {
        this.id = id; this.destinationId = destinationId; this.name = name;
        this.cost = cost; this.startTime = startTime; this.endTime = endTime;
    }

    @Override public String toString() {
        return String.format("[%s] Dest:%-5s %-25s | Cost: Rs.%,d | Slot: %02d:00 - %02d:00",
                id, destinationId, name, cost, startTime, endTime);
    }
}