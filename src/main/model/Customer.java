package model;

import org.json.JSONObject;

import persistence.Writable;

/**
 * Represents a customer of the pharmacy system.
 * A Customer can have identifying information such as name and contact details,
 * and maintains a history of their transactions.
 *
 * Responsibilities:
 * - Store customer details.
 * - Track transactions linked to the customer.
 *
 * Collaborators:
 * - Transaction: Records purchases/dispenses made by the customer.
 * - Store: Manages a list of customers.
 */
public class Customer implements Writable {
    private String name;
    private String email;
    private int phone;

    // EFFECTS: construct a customer with given name
    public Customer(String name, int phone, String email) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Setter and getter method(s)
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return "{name:" + name 
               + ", email:" + email 
               + ", phone:" + phone 
               + '}';
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("email", email);
        json.put("phone", phone);
        return json;
    }
}
