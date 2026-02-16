package model;

import java.time.LocalDate;

import org.json.JSONObject;

import persistence.Writable;

/**
 * Represents expiration details of an item .
 * Used to determine if an item is expired or close to expiring.
 *
 * Responsibilities:
 * - Store and manage expiration date.
 * - Provide utility methods to check if the item is expired.
 *
 * Collaborators:
 * - Item: Uses expiration data to ensure safety of products.
 * - Store: May prevent dispensing expired items.
 */

public class Batch implements Comparable<Batch>, Writable {
    private LocalDate expDate;
    private int quantity;
    
    // EFFECTS: Construct a expiration with given expirate date and quantity
    public Batch(LocalDate exp, int quantity) {
        this.expDate = exp;
        this.quantity = quantity;
    }

    // REQUIRES: amount > 0
    // MODIFIES: this
    // EFFECTS: Add the new amount into the current quantity
    public void receive(int amount) {
        quantity += amount;
    }

    // REQUIRES: amount > 0 and amount <= quantity
    // MODIFIES: this
    // EFFECTS: Take the amount out the current quantity
    public void sell(int amount) {
        quantity -= amount;
    }

    // EFFECTS: Returns true if the item is already expired 
    //          as of today
    public Boolean isExpired() {
        LocalDate today = LocalDate.now();
        return expDate.isBefore(today);
    }

    // EFFECTS: Returns true if the item will expire 
    //          within 3 months from today
    public Boolean isNearlyExpired(int month) {
        LocalDate today = LocalDate.now();
        return !expDate.isBefore(today) && !expDate.isAfter(today.plusMonths(month));
    }

    // Setter and getter method(s)
    public LocalDate getExpDate() {
        return expDate;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public int compareTo(Batch other) {
        return this.expDate.compareTo(other.getExpDate());
    }
    
    @Override
    public String toString() {
        return "{expDate:" + expDate
               + ", quantity:" + quantity 
                + '}';
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
         
        json.put("expDate", expDate.toString());
        json.put("quantity", quantity);

        return json;
    }
    
}
