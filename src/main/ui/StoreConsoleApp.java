package ui;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Scanner;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Batch;
import model.Customer;
import model.Item;
import model.Store;
import model.Transaction;
import model.promotion.CategoryCondition;
import model.promotion.IdCondition;
import model.promotion.NearlyExpiredCondition;
import model.promotion.PriceCondition;
import model.promotion.PromotionManager;
import persistence.Reader;
import persistence.Writer;

/*
* Represents the Store panel
*/
@ExcludeFromJacocoGeneratedReport
public class StoreConsoleApp {
    private Store mainStore;
    private Scanner input;
    private HashMap<Integer, Store> stores;
    private ArrayList<Store> storesArray;

    public StoreConsoleApp() {
        stores = new HashMap<>();
        runStore();
    }

    // MODIFIES: this
    // EFFECTS: processes user input
    private void runStore() {
        boolean keepGoing = true;
        String command = null;
        init();
        while (keepGoing) {
            displayMenu();
            command = input.next();
            command = command.toLowerCase();

            if (command.equals("q")) {
                keepGoing = false;
            } else {
                processCommand(command);
            }
        }
        Writer writer = new Writer("./data/stores.json");
        try {
            writer.open();
            writer.write(stores.values());
            writer.close();
        } catch (FileNotFoundException e) {
            System.out.println("Cannot save file! ");
        }
        System.out.println("\nGoodbye!");
    }

    // MODIFIES: this
    // EFFECTS: initializes accounts
    private void init() {
        Reader reader = new Reader("./data/stores.json");
        storesArray = new ArrayList<>();
        try {
            storesArray = reader.read();
        } catch (IOException e) {
            System.out.println("Cannot load file! ");
        }

        getStores();

        handleAddNewStore();

        mainStore = chooseStore();
        
    }

    // EFFECTS: processes user command
    private void handleAddNewStore() {
        input = new Scanner(System.in);
        input.useDelimiter("\r?\n|\r");
        System.out.println("\nAdd a new store?");
        System.out.println("\ty: yes");
        System.out.println("\tn: no");

        String command = input.next();
        command = command.toLowerCase();

        if (command == "y") {
            createStore();
        } else {
            if (stores.isEmpty()) {
                createStore();
            }
        }
    }

    // EFFECTS : get stores
    private void getStores() {
        for (Store store: storesArray) {
            stores.put(store.getId(), store);
        }
    }   

    // MODIFIES: this
    // EFFECTS: processes user command
    private void createStore() {
        boolean addStore = true;
        while (addStore) {
            System.out.println("Please enter store's ID:");
            int id = input.nextInt();
            System.out.println("Please enter store's name:");
            String name = input.next();
            Store newStore = new Store(id, name);
            stores.put(id, newStore);
            System.out.println("Successfully created store!");
            System.out.println("Do you want to add more stores?");
            System.out.println("\ty: yes");
            System.out.println("\tn: no");

            String command = input.next();
            command = command.toLowerCase();  

            if (command.equals("n")) {
                addStore = false;
            } else if (!command.equals("y")) {
                System.out.println("Selection not valid...");
            }
        }
       

        
    }

    // MODIFIES: this
    // EFFECTS: choose the store which will be operated
    private Store chooseStore() {
        boolean chosen = false;
        Store store = null; 
        int id;

        while (!chosen) {
            System.out.println("Please choose the store by entering the store's ID:");
            
            if (input.hasNextInt()) {
                id = input.nextInt();
                if (stores.containsKey(id)) {
                    store = stores.get(id);
                    System.out.println("You selected: " + store.getName());
                    chosen = true;
                } else {
                    System.out.println("Invalid store ID. Please try again!");
                }
            } else {
                System.out.println("Please enter a valid numeric ID!");
                input.next(); // clear invalid input
            }
        }
        
        return store;
    }


    // EFFECTS: displays menu of options to user
    private void displayMenu() {
        System.out.println("\nSelect from:");
        System.out.println("\tr -> Restock Item");
        System.out.println("\ts -> Sell Item");
        System.out.println("\tt -> Transfer to another store");
        System.out.println("\tg -> Generate Revenue");
        System.out.println("\te -> Get list of expired item");
        System.out.println("\tn -> Get list of items Nearly Expired within 3 months");
        System.out.println("\tli -> Get the list of all items in the store");
        System.out.println("\tlc -> Get the list of all loyal customer in the store");
        System.out.println("\tlt -> Get the list of all transactions in the store");
        System.out.println("\tp -> Launch the promotion program");
        System.out.println("\ta -> Go to another store");
        System.out.println("\tq -> quit");
    }

    // MODIFIES: this
    // EFFECTS: processes user command
    @SuppressWarnings("methodlength")
    private void processCommand(String command) {
        if (command.equals("r")) {
            restockItem();
        } else if (command.equals("s")) {
            sellItem();
        } else if (command.equals("t")) {
            transferToAnotherStore();
        } else if (command.equals("g")) {
            generateRevenue();
        } else if (command.equals("e")) {
            getExpiredItems();
        } else if (command.equals("n")) {
            getNearlyExpiredItems();
        } else if (command.equals("li")) {
            getListOfItems();
        } else if (command.equals("lc")) {
            getListOfLoyalCustomers();
        } else if (command.equals("lt")) {
            getListOfTransactions();
        } else if (command.equals("p")) {
            launchPromotionProgram();
        } else if (command.equals("a")) {
            mainStore = chooseStore();
        } else {
            System.out.println("Selection not valid...");
        }
    }

    // EFFECTS: adds stock to the existing inventory; 
    //          if the item already exists, increase its quantity.
    private void restockItem() {
        System.out.println("Please enter item's ID*");
        int id = input.nextInt();
        System.out.println("Please enter item's name");
        String name = input.next();
        System.out.println("Please enter item's cat");
        String cat = input.next();
        System.out.println("Please enter expired date YYYYMMDD*");
        int date = input.nextInt();
        LocalDate expDate = intToLocalDate(date);
        System.out.println("Please enter quantity*");
        int quantity = input.nextInt();
        System.out.println("Please enter cost*");
        double cost = input.nextFloat();
        System.out.println("Please enter price");
        double price = input.nextFloat();
        PriorityQueue<Batch> batches = new PriorityQueue<>();
        Batch newBatch = new Batch(expDate, quantity);
        batches.add(newBatch);
        
        Item item = new Item(id, name, cat, batches, price, cost);

        mainStore.restockItem(item);
        System.out.println("Successfully restock!");
        
    }

    // EFFECTS: convert Int to Localdate
    private LocalDate intToLocalDate(int dateInt) {
        int year = dateInt / 10000;
        int month = (dateInt / 100) % 100;
        int day = dateInt % 100;
        return LocalDate.of(year, month, day);
    }

    // EFFECTS: sells an item from the inventory by reducing its quantity.
    private void sellItem() {
        System.out.println("Please enter item's ID*");
        int id = input.nextInt();
        System.out.println("Please enter quantity*");
        int quantity = input.nextInt();
        System.out.println("Please enter customer's name");
        String customerName = input.next();
        System.out.println("Please enter customer's email");
        String customerEmail = input.next();
        System.out.println("Please enter customer's phone number");
        int customerPhone = input.nextInt();

        Customer customer = new Customer(customerName, customerPhone, customerEmail);
        mainStore.sellItem(id, quantity, customer);
    }

    // EFFECTS: transfers a specified quantity of an item to another store;
    //          decreases the item quantity in the current store and 
    //          increases it in the target store; 
    //          throws an exception if not enough stock is available.
    private void transferToAnotherStore() {
        System.out.println("Please enter item's ID*");
        int id = input.nextInt();
        System.out.println("Please enter quantity*");
        int quantity = input.nextInt();
        Store anotherStore = chooseStore();

        mainStore.internalTransfer(id, quantity, anotherStore);
    }

    // EFFECTS: calculates and updates total revenue based on all sold items;
    //          returns total revenue generated so far.
    public void generateRevenue() {
        System.out.println("from YYYYMMDD*");
        int date = input.nextInt();
        LocalDate from = intToLocalDate(date);
        System.out.println("to YYYYMMDD*");
        date = input.nextInt();
        LocalDate to = intToLocalDate(date);
        int totalRevenue = mainStore.generateRevenue(from, to);
        System.out.println("Total revenure:" + totalRevenue);
        
    }

    // EFFECTS: returns a list of items whose expiration date has passed;
    //          these items should be removed or flagged from inventory.
    private void getExpiredItems() {
        List<Item> expiredItems = mainStore.getExpiredItems();
        String print = "";
        for (Item item : expiredItems) {
            print += item.toString() + "\n";
        }
        System.out.println(print);
    }

    // EFFECTS: returns a list of items that are close to expiration 
    //          within 3 months of expiry).
    private void getNearlyExpiredItems() {
        List<Item> nearlyExpiredItems = mainStore.getNearlyExpiredItems(3);
        String print = "";
        for (Item item : nearlyExpiredItems) {
            print = item.toString() + "\n";
        }
        System.out.println(print);
    }

    // EFFECTS: returns a list of all items currently in stock 
    //          with their details such as name, quantity, and expiration date.
    private void getListOfItems() {
        HashMap<Integer, Item> items = mainStore.getItems();
        String print = "";
        for (Item item : items.values()) {
            print += item.toString() + "\n";
        }
        System.out.println(print);
    }

    // EFFECTS: returns a list of all items currently in stock 
    //          with their details such as name, quantity, and expiration date.
    private void getListOfLoyalCustomers() {
        HashMap<Integer, Customer> loyalCustomers = mainStore.getLoyalCustomer();
        String print = "";
        for (Customer customer : loyalCustomers.values()) {
            print += customer.toString() + "\n";
        }
        System.out.println(print);
    }

    // EFFECTS: returns a list of all items currently in stock 
    //          with their details such as name, quantity, and expiration date.
    private void getListOfTransactions() {
        HashMap<Integer, Transaction> transactions = mainStore.getTransactions();
        String print = "";
        for (Transaction transaction : transactions.values()) {
            print += transaction.toString() + "\n";
        }
        System.out.println(print);
    }

    // EFFECTS: launch the appropriate promotion program
    private void launchPromotionProgram() {
        System.out.println("\nPlease enter the promotion start date (YYYYMMDD):");
        int date = input.nextInt();
        LocalDate start = intToLocalDate(date);
        System.out.println("\nPlease enter the promotion end date (YYYYMMDD):");
        date = input.nextInt();
        LocalDate end = intToLocalDate(date);
        System.out.println("\nPlease enter the discount rate (e.g., 0.2 for 20%):");
        double discount = input.nextDouble();
        System.out.println("\nSelect promotion type:");
        System.out.println("\tc -> Category-based promotion");
        System.out.println("\tp -> Price range promotion");
        System.out.println("\te -> Expiring items promotion");
        System.out.println("\ti -> Specific item promotion");
        String program = input.next();
        handlePromotion(start, end, discount, program); 
    }

    // EFFECTS: init the appropriate Promotion based on input
    private void handlePromotion(LocalDate start, LocalDate end, double discount, String program) {
        if (program.equals("c")) {
            launchCategoryPromotion(start, end, discount);
        } else if (program.equals("p")) {
            launchPricePromotion(start, end, discount);
        } else if (program.equals("e")) {
            launchExpiringPromotion(start, end, discount);
        } else if (program.equals("i")) {
            launchIDPromotion(start, end, discount);
        } else  {
            System.out.println("Selection not valid...");
        }
    }

    // EFFECTS: prompts user for a category and launches a promotion program 
    //           that applies a discount to all items in the selected category
    private void launchCategoryPromotion(LocalDate start, LocalDate end,double discount) {
        System.out.println("\nPlease enter the category:");
        String category = input.next();
        PromotionManager promotion = new PromotionManager(start, end, new CategoryCondition(category), discount);
        mainStore.setPromotion(promotion);

        System.out.println("\nAll " + category + " items are now " + (discount * 100) + "% off!");

    }

    // EFFECTS: prompts user for a price range and launches a promotion program 
    //           that applies a discount to all items within the specified range
    private void launchPricePromotion(LocalDate start, LocalDate end,double discount) {
        System.out.println("\nPlease enter the lowest price:");
        int lowest = input.nextInt();

        System.out.println("\nPlease enter the highest price:");
        int highest = input.nextInt();

        PromotionManager promotion = new PromotionManager(start, end, new PriceCondition(lowest, highest), discount);
        mainStore.setPromotion(promotion);

       
        System.out.println("\nAll items priced between $" + lowest + " and $" + highest 
                       + " are now " + (discount * 100) + "% off!");
    }

    // EFFECTS: prompts user for an expiration threshold (e.g., number of months)
    //           and launches a promotion program that applies a discount to items 
    //           nearing expiration
    private void launchExpiringPromotion(LocalDate start, LocalDate end, double discount) {
        System.out.println("\nPlease enter the number of months within which the items will expire:");
        int months = input.nextInt();

        PromotionManager promotion = new PromotionManager(start, end, new NearlyExpiredCondition(months), discount);
        mainStore.setPromotion(promotion);

        System.out.println("\nAll items expiring within " + months + " month" + (months > 1 ? "s" : "")
                        + " are now " + (discount * 100) + "% off!");
    }


    // EFFECTS: prompts user for a specific item ID and launches a promotion program 
    //           that applies a discount only to the selected item
    private void launchIDPromotion(LocalDate start, LocalDate end, double discount) {
        System.out.println("\nPlease enter the specific item ID:");
        int id = input.nextInt();

        PromotionManager promotion = new PromotionManager(start, end, new IdCondition(id), discount);
        mainStore.setPromotion(promotion);

        System.out.println("\nItem with ID " + id + " is now " + (discount * 100) + "% off!");
    }

}
