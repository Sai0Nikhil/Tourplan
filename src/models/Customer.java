package models;
import java.util.*;
public class Customer {
    public String name, email;
    public int budget;

    public Customer(String name, String email, int budget) {
        this.name = name; this.email = email; this.budget = budget;
    }

    @Override public String toString() {
        return String.format("%-20s | %-25s | Budget: Rs.%,d", name, email, budget);
    }
}