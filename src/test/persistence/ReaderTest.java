package persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;


import model.Batch;
import model.Customer;
import model.Item;
import model.Store;
import model.Transaction;
import model.promotion.CategoryCondition;
import model.promotion.PromotionManager;

import org.junit.jupiter.api.Test;


public class ReaderTest {

    @Test
    public void testReaderNonExistentFile() {
        Reader reader = new Reader("./data/noSuchFile.json");
        try {
            reader.read();
            fail("IOException expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    void testReaderEmptyStore() {
        Reader reader = new Reader("./data/testReaderEmptyStore.json");
        try {
            ArrayList<Store> stores = reader.read();
            assertEquals(0, stores.size());
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }

    @Test
    void testReaderGeneralStore() {
        Reader reader = new Reader("./data/testReaderGeneralStores.json");
        try {
            ArrayList<Store> stores = reader.read();
            Store storeTest = stores.get(0);
            testStore(storeTest);

            Item itemTest = storeTest.getItems().get(123);
            testItems(itemTest); 

            Customer customerTest = storeTest.getLoyalCustomer().get(123456789);
            testCustomers(customerTest);
            
            Transaction transactionTest = storeTest.getTransactions().get(1);
            LocalDate date = LocalDate.of(2025, 10, 15);
            testTransations(transactionTest, date);

            PromotionManager promotion = storeTest.getPromotion();
            testPromotion(promotion);
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }

    private void testPromotion(PromotionManager promotion) {
        assertEquals(LocalDate.of(2025, 10, 15), promotion.getStart());
        assertEquals(LocalDate.of(2025, 11, 30), promotion.getEnd());
        assertTrue(promotion.getDiscount() == 0.5);
        CategoryCondition condition = (CategoryCondition) promotion.getCriteria();
        assertEquals("test", condition.getCategory());
    }

    private void testTransations(Transaction transactionTest, LocalDate date) {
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
        assertEquals(100, itemTest.getTotalQuantity());
        assertEquals(100, itemTest.getCost());
        assertEquals(150, itemTest.getPrice());

        Batch batchTest = itemTest.getBatches().poll();
        LocalDate expDate = LocalDate.of(2025, 12, 31);
        assertEquals(expDate, batchTest.getExpDate());
        assertEquals(100, batchTest.getQuantity());
    }

    private void testStore(Store storeTest) {
        assertEquals(123, storeTest.getId());
        assertEquals("hMart", storeTest.getName());
        assertEquals(1, storeTest.getItems().size());
        assertEquals(1, storeTest.getLoyalCustomer().size());
        assertEquals(1, storeTest.getTransactions().size());
    }


}
