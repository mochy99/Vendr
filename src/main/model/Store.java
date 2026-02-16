package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import model.event.Event;
import model.event.EventLog;
import model.promotion.PromotionManager;
import persistence.Writable;

/**
 * Represents the store system.
 * The Store manages the inventory, customers, and transactions.
 *
 * Responsibilities:
 * - Maintain a list of items in inventory.
 * - Keep track of registered customers.
 * - Record all transactions.
 *
 * Collaborators:
 * - Customer: Customers who interact with the store.
 * - Item: Inventory products managed by the store.
 * - Transaction: Records operations performed in the store.
 */
public class Store implements Writable {
    private int id;
    private String name;
    private HashMap<Integer, Item> items;
    private HashMap<Integer, Customer> loyalCustomer;
    private HashMap<Integer, Transaction> transactions;
    private PromotionManager promotion;

  
    // EFFECTS: construct store with given id and name, 
    //          and empty list applied for items, customers, transactions
    public Store(int id, String name) {
        this.id = id;
        this.name = name;
        items = new HashMap<>();
        loyalCustomer = new HashMap<>();
        transactions = new HashMap<>();
        promotion = null;
    }

    // EFFECTS: construct store with given id, name, items, customers, and transactions
    //          For loading from JSON
    public Store(int id, String name, HashMap<Integer, Item> items, HashMap<Integer, Customer>  customers, 
                HashMap<Integer, Transaction> transactions, PromotionManager promotion) {
        this.id = id;
        this.name = name;
        this.items = items;
        this.loyalCustomer = customers;
        this.transactions = transactions;
        this.promotion = promotion;
    }

    // MODIFIES: this
    // EFFECTS: increases the quantity of the given item in inventory by the item's quantity;
    //          if the item is not already in inventory, adds it as a new entry
    public void restockItem(Item item) {
        if (items.containsKey(item.getId())) {
            Item curItem = items.get(item.getId());
            for (Batch batch : item.getBatches()) {
                curItem.receiveStock(batch.getExpDate(), batch.getQuantity());
            }
            curItem.setName(item.getName());
            curItem.setCategory(item.getCategory());
            curItem.setPrice(item.getPrice());
            curItem.setCost(item.getCost());
        } else {
            items.put(item.getId(), item);
        }
        EventLog.getInstance().logEvent(new Event("Item " + item.getId() + "-" + item.getName() 
                                                 + " was added to the store " + name + " with a quantity of " 
                                                 + item.getTotalQuantity() + "."));
        
    }

    // REQUIRES: items.containsKey(id)
    //           quantity > 0 and quantity <= items.get(id).getTotalQuantity()
    // MODIFIES: this
    // EFFECTS: decreases the quantity of the given item in inventory by 1 (or specified amount);
    //          records a transaction for the customer, if customer spend more than $500, add to loyal customer
    //          Apply promotion if it is applicable.
    public void sellItem(int id, int quantity, Customer customer) {
        ArrayList<Item> soldItems = new ArrayList<>();
        Item soldItem = handleSoldItem(id, quantity);
        soldItems.add(soldItem);
        handleNewTransaction(customer, soldItems); 
    }

    // REQUIRES: request has item exists in the store
    //           quantity > 0 and quantity <= items.get(id).getTotalQuantity()
    // MODIFIES: this
    // EFFECTS: decreases the quantity of the given item in inventory by 1 (or specified amount);
    //          records a transaction for the customer, if customer spend more than $500, add to loyal customer
    //          Apply promotion if it is applicable.
    public void sellItem(HashMap<Integer, Integer> request, Customer customer) {
        ArrayList<Item> soldItems = new ArrayList<>();
        for (int id : request.keySet()) {
            Item soldItem = handleSoldItem(id, request.get(id));
            soldItems.add(soldItem);
        }
        handleNewTransaction(customer, soldItems); 
       
    }

    // EFFECTS: handlde sold item with appropriate promotion
    private Item handleSoldItem(int id, int quantity) {
        Item curItem =  items.get(id);
        if (promotion != null && promotion.isApplied(curItem)) {
            curItem.setDiscount(promotion.getDiscount());
        } else {
            curItem.setDiscount(0);
        }
        Item soldItem = curItem.sellItem(quantity);
        EventLog.getInstance().logEvent(new Event("Item " + id + "-" + curItem.getName()  
                                                 + " was sold at " + name + " with a quantity of " 
                                                 + quantity + "."));
        return soldItem;
    }
    
    //EFFECTS: handle to generate the new transaction by given list of items and customer
    private void handleNewTransaction(Customer customer, ArrayList<Item> soldItems) {
        int transactionId = transactions.size() + 1;
        Transaction newTransaction = new Transaction(transactionId, LocalDate.now(), soldItems, customer);
        transactions.put(transactionId, newTransaction);
        if (transactions.get(transactionId).getTotalSales() >= 500 & !loyalCustomer.containsKey(customer.getPhone())) {
            loyalCustomer.put(customer.getPhone(),customer);
        }
        EventLog.getInstance().logEvent(new Event("A new transaction #" + transactionId 
                                        + " has been recorded at " + name + "."));
    }

    // REQUIRES: to <= Date.currentDate(); from <= to
    // EFFECTS: returns the total revenue generated from all transactions 
    //          that occurred between the given date range [from, to]; 
    //          if no transactions occurred in that range, returns 0
    public int generateRevenue(LocalDate from, LocalDate to) {
        int totalRevenue = 0;
        for (Transaction transaction : findTransactionsByDate(from, to)) {
            totalRevenue += transaction.getTotalSales();   
        }
        return totalRevenue;
    }

    // REQUIRES: quantity > 0 and quantity <= item.getQuantity()
    // MODIFIES: this
    // EFFECTS: decreases the quantity of the given item in inventory by 1 (or specified amount);
    //          records a transaction for the Store;
    public void internalTransfer(int id, int quantity, Store anotherStore) {
        Item soldItem = this.items.get(id).sellItem(quantity);
        anotherStore.restockItem(soldItem);
    }

    // EFFECTS: returns a list of all items in inventory whose expiration date 
    //          is earlier than or equal to the current date;
    //          returns an empty list if no items are expired
    public List<Item> getExpiredItems() {
        ArrayList<Item> expiredItem = new ArrayList<>();
        for (Item item : this.items.values()) {
            if (item.isExpired()) {
                expiredItem.add(item);
            }
        }
        return expiredItem;
    }

    // EFFECTS: returns a list of all items in inventory that are either expired 
    //          or will expire within the next 3 months;
    //          returns an empty list if no such items are found
    public List<Item> getNearlyExpiredItems(int month) {
        ArrayList<Item> nearlyExpiredItem = new ArrayList<>();
        for (Item item : this.items.values()) {
            if (item.isNearExpired(month)) {
                nearlyExpiredItem.add(item);
            }
        }
        return nearlyExpiredItem;
    }

    // EFFECTS: returns the customer with the given phone number,
    //          or null if no matching customer exists
    public Customer findCustomerByPhone(int phone) {
        return loyalCustomer.get(phone);
    }

    // EFFECTS: returns the item with the given id,
    //          or null if no matching item exists
    public Item findItemById(int id) {
        return items.get(id);
    }

    // EFFECTS: retur list of transaction by given phone of customer
    //          or null if no matching customer exists
    public ArrayList<Transaction> findTransactionsByCustomerPhone(int phone) {
        ArrayList<Transaction> transactions = new ArrayList<>();
        for (Transaction transaction: this.transactions.values()) {
            if (transaction.getCustomer().getPhone() == phone) {
                transactions.add(transaction);
            }
        }
        return transactions;

    }

    // EFFECTS: retur list of transaction by given phone of customer
    //          or null if no matching customer exists
    public ArrayList<Transaction> findTransactionsByDate(LocalDate from, LocalDate to) {
        ArrayList<Transaction> transactions = new ArrayList<>();
        for (Transaction transaction: this.transactions.values()) {
            if (transaction.getDate().isAfter(from) && transaction.getDate().isBefore(to)) {
                transactions.add(transaction);
            }
        }
        return transactions;
    }

    // Setter and getter method(s)
    public void setPromotion(PromotionManager newPromotion) {
        this.promotion = newPromotion;
        EventLog.getInstance().logEvent(new Event("The new promotion has been applied."));
    }

    public PromotionManager getPromotion() {
        return promotion;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public HashMap<Integer, Item> getItems() {
        return items;
    }

    public HashMap<Integer, Customer> getLoyalCustomer() {
        return loyalCustomer;
    }

    public HashMap<Integer, Transaction> getTransactions() {
        return transactions;
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("id",id);
        json.put("name",name);
        JSONArray itemJsonArray = new JSONArray();
        for (Item item: items.values()) {
            itemJsonArray.put(item.toJson());
        }
        json.put("items",itemJsonArray);
        JSONArray customerJsonArray = new JSONArray();
        for (Customer customer: loyalCustomer.values()) {
            customerJsonArray.put(customer.toJson());
        }
        json.put("customers",customerJsonArray);
        JSONArray transactionJsonArray = new JSONArray();
        for (Transaction transaction: transactions.values()) {
            transactionJsonArray.put(transaction.toJson());
        }
        json.put("transactions",transactionJsonArray);
        handlePromotion(json);
        return json;
    }

    // MODIFIES: json
    // EFFECTS: if promotion is null, stores JSONObject.NULL under key "promotion";
    //          otherwise, stores the JSON representation of promotion
    private void handlePromotion(JSONObject json) {
        if (promotion == null) {
            json.put("promotion", JSONObject.NULL);
        } else {
            json.put("promotion", promotion.toJson());
        }
    }
}
