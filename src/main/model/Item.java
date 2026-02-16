package model;

import java.util.PriorityQueue;

import org.json.JSONArray;
import org.json.JSONObject;

import persistence.Writable;

import java.time.LocalDate;

/**
 * Represents an item in the pharmacy's inventory, such as a medication or supply.
 * Each Item has an identifier, quantity, and expiration details.
 *
 * Responsibilities:
 * - Store identifying and inventory information.
 * - Keep track of expiration through an Expiration object.
 *
 * Collaborators:
 * - Store: Manages items in inventory.
 * - Transaction: Updates item quantity when purchased or dispensed.
 * - Expiration: Tracks shelf life of the item.
 */

public class Item implements Writable {
    private int id;
    private String name;
    private String category;
    private PriorityQueue<Batch> batches;
    private double price;
    private double cost;
    private double discount;

    // EFFECTS: Constructs an item with the given id, name, category, batches, price, cost, discount is zero.
    public Item(int id, String name, String category, PriorityQueue<Batch> batches, double price, double cost) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.batches = batches;
        this.price = price;
        this.cost = cost;
        discount = 0;
    }

    // EFFECTS: Constructs an item with the given id, name, category, batch, price, cost, discount is zero.
    public Item(int id, String name, String category, Batch batch, double price, double cost) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.batches = new PriorityQueue<>();
        batches.add(batch);
        this.price = price;
        this.cost = cost;
        discount = 0;
    }


    
    // REQUIRES: quantity > 0
    // MODIFIES: this
    // EFFECTS: increases the stock of this item by the given quantity
    public void receiveStock(LocalDate expDate, int quantity) {
        Boolean added = false;
        for (Batch batch : batches) {
            if (expDate.isEqual(batch.getExpDate())) {
                batch.receive(quantity);
                added = true;
                break;
            }
        }
        
        if (!added) {
            Batch newBatch = new Batch(expDate, quantity);
            batches.add(newBatch);
        } 
        
    }

    

    // REQUIRES: quantity > 0; current stock >= quantity
    // MODIFIES: this
    // EFFECTS: Decreases the stock of this item by the given quantity. 
    //          Used in case transfer to another store without promotion.
    public Item sellItem(int quantity) {
        Item result = new Item(id, name, category, new PriorityQueue<>(), price * (1 - discount), cost);
        PriorityQueue<Batch> expiredBatches = new PriorityQueue<>();
        PriorityQueue<Batch> notExpiredBatches = new PriorityQueue<>();
        
        for (Batch batch : batches) {
            if (batch.isExpired()) {
                expiredBatches.add(batch);
            } else {
                notExpiredBatches.add(batch);
            }
        }
      
        handleGetBatches(quantity, result, notExpiredBatches);
        for (Batch batch : expiredBatches) {
            notExpiredBatches.add(batch);
        }
        batches = notExpiredBatches;
        
        return result;
    }

    // MODIFIES: this
    // EFFECTS: Decreases the stock of this item by the given quantity. 
    //          Used in case transfer to another store without promotion.
    private void handleGetBatches(int quantity, Item result, PriorityQueue<Batch> notExpiredBatches) {
        while (quantity > 0) {
            Batch curBatch = notExpiredBatches.peek();
            int take = Math.min(quantity, curBatch.getQuantity());
            result.receiveStock(curBatch.getExpDate(), take);
            curBatch.sell(take);
            if (curBatch.getQuantity() == 0) {
                notExpiredBatches.poll();
            }
            quantity -= take;
        }
    }

 
    // EFFECTS: returns true if the current date is after the item's expiration date,
    //          false otherwise
    public Boolean isExpired() {
        for (Batch batch : batches) {
            if (batch.isExpired()) {
                return true;
            }
        }
        return false;
    }

    
    // EFFECTS: returns true if the item will expire within next 3 months,
    //          false otherwise
    public Boolean isNearExpired(int month) {
        for (Batch batch : batches) {
            if (batch.isNearlyExpired(month)) {
                return true;
            }
        }
        return false;
    }

    // Setter and getter method(s)
    public void setDiscount(double newDiscount) {
        this.discount = newDiscount;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(String cat) {
        this.category = cat;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getTotalQuantity() {
        int total = 0;
        for (Batch batch : batches) {
            total += batch.getQuantity();
        }
        return total;
    }

    public PriorityQueue<Batch> getBatches() {
        return batches;
    }

    public double getCost() {
        return cost;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        String batchesString = "";
        for (Batch batch : batches) {
            batchesString = batchesString  + batch.toString() + " ";
        }
        return "{id:" + id 
               + ", name:" + name 
               + ", category:" + category 
               + ", batches:[" + batchesString 
               + "], price:" + price 
               + ", cost:" + cost 
               + '}';
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("name", name);
        json.put("category", category);

        JSONArray batchJsonArray = new JSONArray();
        for (Batch batch: batches) {
            batchJsonArray.put(batch.toJson());
        }
        json.put("batches", batchJsonArray);
        json.put("cost", cost);
        json.put("price", price);
        return json;
    }
}
