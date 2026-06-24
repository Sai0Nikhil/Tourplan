package models;
import java.util.*;
public class Booking {
    public String id, customerName, hotelName, date;
    public int price;

    public Booking(String id, String customerName, String hotelName, int price, String date) {
        this.id = id; this.customerName = customerName; this.hotelName = hotelName;
        this.price = price; this.date = date;
    }

    @Override public String toString() {
        return String.format("[%s] %-15s -> %-25s | Price: Rs.%,d | Date: %s", id, customerName, hotelName, price, date);
    }
}