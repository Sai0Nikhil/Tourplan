package models;
import java.util.*;
public class Route {
    public String source, destination;
    public int cost, timeHours;

    public Route(String source, String destination, int cost, int timeHours) {
        this.source = source; this.destination = destination;
        this.cost = cost; this.timeHours = timeHours;
    }

    @Override public String toString() {
        return String.format("%s ➔ %s | Cost: Rs.%,d | Duration: %2d hrs", source, destination, cost, timeHours);
    }
}