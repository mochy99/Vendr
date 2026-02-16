package persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.stream.Stream;

import org.json.JSONArray;
import org.json.JSONObject;

import model.Batch;
import model.Customer;
import model.Item;
import model.Store;
import model.Transaction;
import model.event.EventLog;
import model.promotion.CategoryCondition;
import model.promotion.EligibilityCriteria;
import model.promotion.IdCondition;
import model.promotion.NearlyExpiredCondition;
import model.promotion.PriceCondition;
import model.promotion.PromotionManager;

public class Reader {
    private String source;

    // EFFECTS: constructs reader to read from source file
    public Reader(String source) {
        this.source = source;

    }

    // EFFECTS: reads onject from file and returns it;
    // throws IOException if an error occurs reading data from file
    public ArrayList<Store> read() throws IOException {
        String jsonData = readFile(source);
        JSONObject jsonObject = new JSONObject(jsonData);
        ArrayList<Store> stores = new ArrayList<>();
        JSONArray storeArray = jsonObject.getJSONArray("stores");
        for (int i = 0; i < storeArray.length(); i++) {
            JSONObject json = storeArray.getJSONObject(i);
            Store store = parseStore(json);
            stores.add(store);

        }
        EventLog.getInstance().clear();
        return stores;
    }


    // EFFECTS: reads source file as string and returns it
    private String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(s -> contentBuilder.append(s));
        }

        return contentBuilder.toString();
    }

   
    // EFFECTS:  parses store from JSON object and returns it
    protected Store parseStore(JSONObject jsonObject) {
        int id = jsonObject.getInt("id");
        String name = jsonObject.getString("name");
        HashMap<Integer, Item> items = new HashMap<>();
        HashMap<Integer, Customer> loyalCustomer = new HashMap<>();
        HashMap<Integer, Transaction> transactions = new HashMap<>();
        JSONArray itemArray = jsonObject.getJSONArray("items");

        handleItems(items, itemArray);

        JSONArray customerArray = jsonObject.getJSONArray("customers");
        handleCustomers(loyalCustomer, customerArray);

        JSONArray transactionArray = jsonObject.getJSONArray("transactions");
        handleTransactions(transactions, transactionArray);
        PromotionManager promotion = null;
        if (!jsonObject.isNull("promotion")) {
            promotion = parsePromotion(jsonObject.getJSONObject("promotion"));
        }
        return new Store(id, name, items, loyalCustomer, transactions, promotion);
    }

    // MODIFIES: items
    // EFFECTS: parses each JSONObject in itemArray into an Item using parseItem;
    //          adds each Item to items with its id as the key
    private void handleItems(HashMap<Integer, Item> items, JSONArray itemArray) {
        for (int i = 0; i < itemArray.length(); i++) {
            JSONObject json = itemArray.getJSONObject(i);
            Item item = parseItem(json);
            items.put(item.getId(), item);
        }
    }

    // MODIFIES: loyalCustomer
    // EFFECTS: parses each JSONObject in customerArray into a Customer using parseCustomer;
    //          adds each Customer to loyalCustomer with its phone number as the key
    private void handleCustomers(HashMap<Integer, Customer> loyalCustomer, JSONArray customerArray) {
        for (int i = 0; i < customerArray.length(); i++) {
            JSONObject json = customerArray.getJSONObject(i);
            Customer customer = parseCustomer(json);
            loyalCustomer.put(customer.getPhone(), customer);
        }
    }

    // MODIFIES: transactions
    // EFFECTS: parses each JSONObject in transactionArray into a Transaction using parseTransaction;
    //          adds each Transaction to transactions with its id as the key
    private void handleTransactions(HashMap<Integer, Transaction> transactions, JSONArray transactionArray) {
        for (int i = 0; i < transactionArray.length(); i++) {
            JSONObject json = transactionArray.getJSONObject(i);
            Transaction transaction = parseTransaction(json);
            transactions.put(transaction.getId(), transaction);
        }
    }


    // EFFECTS:  parses item from JSON object and returns it
    protected Item parseItem(JSONObject jsonObject) {
        int id = jsonObject.getInt("id");
        String name = jsonObject.getString("name");
        String category = jsonObject.getString("category");
        PriorityQueue<Batch> batches = new PriorityQueue<>();
        double price = jsonObject.getDouble("price");
        double cost = jsonObject.getDouble("cost");

        Item item = new Item(id, name, category, batches, price, cost);
        addBatches(item, jsonObject);
        return item;
    }

    // MODIFIES: item
    // EFFECTS:  receive the stocks from given batches
    protected void addBatches(Item item, JSONObject jsonObject) {
        JSONArray jsonArray = jsonObject.getJSONArray("batches");
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject batchJson = jsonArray.getJSONObject(i);
            Batch batch = parseBatch(batchJson);
            item.receiveStock(batch.getExpDate(), batch.getQuantity());
        }

    }

    // EFFECTS:  parses batch from JSON object and returns it
    protected Batch parseBatch(JSONObject jsonObject) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate expDate = LocalDate.parse(jsonObject.getString("expDate"), formatter);
        int quantity = jsonObject.getInt("quantity");
        return new Batch(expDate, quantity);
    }

    /// EFFECTS:  parses customer from JSON object and returns it
    protected Customer parseCustomer(JSONObject jsonObject) {
        String name = jsonObject.getString("name");
        String email = jsonObject.getString("email");
        int phone = jsonObject.getInt("phone");
        return new Customer(name, phone, email);
    }

    // EFFECTS:  parses transaction from JSON object and returns it
    protected Transaction parseTransaction(JSONObject jsonObject) {
        int id = jsonObject.getInt("id");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate date = LocalDate.parse(jsonObject.getString("date"), formatter);
        ArrayList<Item> items = new ArrayList<>();
        JSONArray jsonArray = jsonObject.getJSONArray("items");
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject json = jsonArray.getJSONObject(i);
            Item item = parseItem(json);
            items.add(item);
        }
        Customer customer = parseCustomer(jsonObject.getJSONObject("customer"));
        return new Transaction(id, date, items, customer);
    }

    // EFFECTS: parses the "promotion" field from the given JSON object and returns a Promotion object
    //           with start date, end date, condition, and discount
    private PromotionManager parsePromotion(JSONObject jsonObject) {
        LocalDate start = LocalDate.parse(jsonObject.getString("start"), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDate end = LocalDate.parse(jsonObject.getString("end"), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        double discount = jsonObject.getDouble("discount");

        JSONObject criteriaJson = jsonObject.getJSONObject("criteria");
        String type = criteriaJson.getString("type");

        EligibilityCriteria condition = null;
        condition = handlePromotion(criteriaJson, type, condition);
        return new PromotionManager(start, end, condition, discount);
    }
    
    // EFFECTS: based on the given type, parses corresponding fields from criteriaJson
    //          and returns an EligibilityCriteria object representing that condition:
    //          - "category": returns new CategoryCondition using "category" value
    //          - "id": returns new IdCondition using "id" value
    //          - "clearance": returns new NearlyExpiredCondition using "month" value
    //          - "price": returns new PriceCondition using "lowest" and "highest" values
    //          if type does not match any case, returns the original condition
    private EligibilityCriteria handlePromotion(JSONObject criteriaJson, String type, EligibilityCriteria condition) {
        switch (type.toLowerCase()) {
            case "category":
                String category = criteriaJson.getString("category");
                condition = new CategoryCondition(category);
                break;
            case "id":
                Integer id =  criteriaJson.getInt("id");
                condition = new IdCondition(id);
                break;
            case "clearance":
                Integer month =  criteriaJson.getInt("month");
                condition = new NearlyExpiredCondition(month);
                break;
            case "price":
                int lowest = criteriaJson.getInt("lowest");
                int highest = criteriaJson.getInt("highest");
                condition = new PriceCondition(lowest, highest);
                break;
        }
        return condition;
    }
}
