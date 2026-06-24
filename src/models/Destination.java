package models;
import java.util.*;
public class Destination {
    public String id, name, country, description;
    public double rating;

    public Destination(String id, String name, String country, String description, double rating) {
        this.id = id; this.name = name; this.country = country;
        this.description = description; this.rating = rating;
    }

    @Override public String toString() {
        return String.format("[%s] %-15s | %-15s | Rating: %.1f | %s", id, name, country, rating, description);
    }
}