package model;

import java.time.LocalDate;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

import persistence.Writable;


/**
 * Represents a transaction in the pharmacy system, such as a purchase or dispense.
 * A Transaction involves a customer, an item, and a specified quantity.
 *
 * Responsibilities:
 * - Record details of a purchase or dispense event.
 * - Update inventory based on the transaction type.
 * - Maintain transaction date and type.
 *
 * Collaborators:
 * - Customer: Who the transaction belongs to.
 * - Item: The item being purchased/dispensed.
 * - Store: Logs and manages all transactions.
 */

public class Transaction implements Writable {
    private int id;
    private LocalDate date;
    private ArrayList<Item>  items;
    private Customer customer;
    private int totalSales;

    // EFFECTS: constructs a transaction with given id, date, items, and customer
    public Transaction(int id, LocalDate date, ArrayList<Item> items, Customer customer) {
        this.id = id;
        this.date = date;
        this.items = items;
        this.customer = customer;
        this.totalSales = calculateTotalSale(items);
    }

    // EFFECTS: calculates and returns the total cost of the given list of items;
    private int calculateTotalSale(ArrayList<Item> items) {
        int total = 0;
        for (Item item : items) {
            total += item.getTotalQuantity() * item.getPrice();
        }
        return total;
    }

    // Setter and getter methods
    public int getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public ArrayList<Item> getItems() {
        return items;
    }

    public Customer getCustomer() {
        return customer;
    }

    public int getTotalSales() {
        return totalSales;
    }
    
    @Override
    public String toString() {
        String itemsString = "";
        for (Item item : items) {
            itemsString = itemsString  + item.toString() + " ";
        }
        return "{id:" + id 
               + ", date:" + date.getYear() + "-" + date.getMonthValue() + "-" + date.getDayOfMonth() 
               + ", items:[" + itemsString 
               + "], customer:" + customer.toString() 
               + '}';
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("date", date.toString());

        JSONArray itemJsonArray = new JSONArray();
        for (Item item: items) {
            itemJsonArray.put(item.toJson());
        }
        json.put("customer", customer.toJson());
        json.put("totalSales", totalSales);

        json.put("items",itemJsonArray);
        return json;
    }
}
