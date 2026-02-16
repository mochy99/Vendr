package persistence;

import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

import java.util.PriorityQueue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.*;
import model.promotion.CategoryCondition;
import model.promotion.IdCondition;
import model.promotion.NearlyExpiredCondition;
import model.promotion.PriceCondition;
import model.promotion.PromotionManager;

public class WriterTest {
    private ArrayList<Store> storesArray;
    private Store store;

    @BeforeEach
    void runBefore() {
        storesArray = new ArrayList<>();
        store = new Store(123, "hMart");
        PriorityQueue<Batch> batches = new PriorityQueue<>();
        batches.add(new Batch(LocalDate.of(2025, 12, 31), 90));
        Item item = new Item(123, "candy", "food", batches, 150, 100);
        store.restockItem(item);
        Customer customerA = new Customer("Mochy", 123456789, "mochy@ubc.ca");
        store.sellItem(123, 10, customerA);
        storesArray.add(store);
    }

    @Test
    void testWriterInvalidFile() {
        try {
            Writer writer = new Writer("./data/my\0illegal:fileName.json");
            writer.open();
            fail("IOException was expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    void testWriterEmptyStore() {
        try {
            ArrayList<Store> stores = new ArrayList<>();
            Writer writer = new Writer("./data/testWriterEmptyStore.json");
            writer.open();
            writer.write(stores);
            writer.close();

            new Reader("./data/testReaderEmptyStore.json");
   
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

    @Test
    void testWriterGeneralStores() {
        try {
            PromotionManager promotionTest = new PromotionManager(LocalDate.of(2025, 10, 15), 
                                            LocalDate.of(2025, 11, 30), new CategoryCondition("Snack"), 0.5);
            store.setPromotion(promotionTest);

            Writer writer = new Writer("./data/testWriterGeneralStore.json");
            writer.open();
            writer.write(storesArray);
            writer.close();

            Reader reader = new Reader("./data/testWriterGeneralStore.json");

            ArrayList<Store> stores = reader.read();
            Store storeTest = stores.get(0);
            testStore(storeTest);

            Item itemTest = storeTest.getItems().get(123);
            testItems(itemTest); 


            Customer customerTest = storeTest.getLoyalCustomer().get(123456789);
            testCustomers(customerTest);
            
            Transaction transactionTest = storeTest.getTransactions().get(1);
            testTransactions(transactionTest);

            PromotionManager promotion = storeTest.getPromotion();
            testPromtion(promotion);

        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

    private void testPromtion(PromotionManager promotion) {
        assertEquals(LocalDate.of(2025, 10, 15), promotion.getStart());
        assertEquals(LocalDate.of(2025, 11, 30), promotion.getEnd());
        assertTrue(promotion.getDiscount() == 0.5);
        CategoryCondition condition = (CategoryCondition) promotion.getCriteria();
        assertEquals("Snack", condition.getCategory());
    }

    private void testTransactions(Transaction transactionTest) {
        LocalDate date = LocalDate.now();
        assertEquals(1, transactionTest.getId());              
        assertEquals(date, transactionTest.getDate());
        
        Item soldItem = transactionTest.getItems().get(0);
        assertEquals(123, soldItem.getId());
        assertEquals("candy", soldItem.getName());
        assertEquals("food", soldItem.getCategory());
        assertEquals(10, soldItem.getTotalQuantity());
        assertEquals(100, soldItem.getCost());
        assertEquals(150, soldItem.getPrice());

        Customer customer = transactionTest.getCustomer();
        testCustomers(customer);

        assertEquals(10 * 150, transactionTest.getTotalSales());
    }

    private void testCustomers(Customer customerTest) {
        assertEquals("Mochy", customerTest.getName());
        assertEquals(123456789, customerTest.getPhone());
        assertEquals("mochy@ubc.ca", customerTest.getEmail());
    }

    private void testItems(Item itemTest) {
        assertEquals(123, itemTest.getId());
        assertEquals("candy", itemTest.getName());
        assertEquals("food", itemTest.getCategory());
        assertEquals(80, itemTest.getTotalQuantity());
        assertEquals(100, itemTest.getCost());
        assertEquals(150, itemTest.getPrice());

        Batch batchTest = itemTest.getBatches().poll();
        LocalDate expDate = LocalDate.of(2025, 12, 31);
        assertEquals(expDate, batchTest.getExpDate());
        assertEquals(80, batchTest.getQuantity());
    }

    private void testStore(Store storeTest) {
        assertEquals(123, storeTest.getId());
        assertEquals("hMart", storeTest.getName());
        assertEquals(1, storeTest.getItems().size());
        assertEquals(1, storeTest.getLoyalCustomer().size());
        assertEquals(1, storeTest.getTransactions().size());
    }

    @Test
    void testWritePromotionID() {
        try {
            PromotionManager promotionTest = new PromotionManager(LocalDate.of(2025, 10, 15),
                                            LocalDate.of(2025, 11, 30), new IdCondition(1), 0.0);
            store.setPromotion(promotionTest);

            storesArray.add(store);
            Writer writer = new Writer("./data/testWriterGeneralStore.json");
            writer.open();
            writer.write(storesArray);
            writer.close();

            Reader reader = new Reader("./data/testWriterGeneralStore.json");

            ArrayList<Store> stores = reader.read();
            Store storeTest = stores.get(0);
            PromotionManager promotion = storeTest.getPromotion();
            IdCondition condition = (IdCondition) promotion.getCriteria();
            assertEquals(1, condition.getId());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

    @Test
    void testWritePromotionNearlyExpired() {
        try {
            PromotionManager promotionTest = new PromotionManager(LocalDate.of(2025, 10, 15),
                                            LocalDate.of(2025, 11, 30), new NearlyExpiredCondition(1), 
                                            0.5);
            store.setPromotion(promotionTest);

            storesArray.add(store);
            Writer writer = new Writer("./data/testWriterGeneralStore.json");
            writer.open();
            writer.write(storesArray);
            writer.close();
            
            Reader reader = new Reader("./data/testWriterGeneralStore.json");
            ArrayList<Store> stores = reader.read();
            Store storeTest = stores.get(0);
            PromotionManager promotion = storeTest.getPromotion();
           
            NearlyExpiredCondition condition = (NearlyExpiredCondition) promotion.getCriteria();
            assertEquals(1, condition.getMonth());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

    

    @Test
    void testWritePromotionPrice() {
        try {
            PromotionManager promotionTest = new PromotionManager(LocalDate.of(2025, 10, 15),
                                                LocalDate.of(2025, 11, 30), new PriceCondition(1, 2), 
                                                0.5);
            store.setPromotion(promotionTest);

            storesArray.add(store);
            Writer writer = new Writer("./data/testWriterGeneralStore.json");
            writer.open();
            writer.write(storesArray);
            writer.close();

            Reader reader = new Reader("./data/testWriterGeneralStore.json");
            ArrayList<Store> stores = reader.read();
            Store storeTest = stores.get(0);
            PromotionManager promotion = storeTest.getPromotion();
            assertEquals(LocalDate.of(2025, 10, 15), promotion.getStart());
            assertEquals(LocalDate.of(2025, 11, 30), promotion.getEnd());
            assertTrue(promotion.getDiscount() == 0.5);
            PriceCondition condition = (PriceCondition) promotion.getCriteria();
            assertEquals(1, condition.getLowest());
            assertEquals(2, condition.getHighest());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }
    
    @Test
    void testWritePromotionNull() {
        try {
            Writer writer = new Writer("./data/testWriterGeneralStore.json");
            writer.open();
            writer.write(storesArray);
            writer.close();

            Reader reader = new Reader("./data/testWriterGeneralStore.json");
            ArrayList<Store> stores = reader.read();
            Store storeTest = stores.get(0);
            PromotionManager promotion = storeTest.getPromotion();
         
            assertEquals(null, promotion);
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }
}
