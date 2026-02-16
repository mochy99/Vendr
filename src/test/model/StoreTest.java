package model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.promotion.CategoryCondition;
import model.promotion.IdCondition;
import model.promotion.PromotionManager;

@ExcludeFromJacocoGeneratedReport
public class StoreTest {
    Store storeTest;
    Item itemTest1;
    Item itemTest2;
    LocalDate today;
    Customer customerTest;
    
    @BeforeEach
    void runBefore() {
        storeTest = new Store(123, "main");
        today = LocalDate.now();
        PriorityQueue<Batch> batches1 = new PriorityQueue<>();
        batches1.add(new Batch(today.plusMonths(2), 10));
        PriorityQueue<Batch> batches2 = new PriorityQueue<>();
        batches2.add(new Batch(today.plusMonths(7), 10));
        itemTest1 = new Item(1, "test", "cat", batches1, 110, 100);
        itemTest2 = new Item(2, "test", "cat", batches2, 30, 20);
        customerTest = new Customer("test", 0, null);
        storeTest.restockItem(itemTest1);
    }

    

    @Test
    void constructorTest() {
        assertEquals(123, storeTest.getId());
        assertEquals("main", storeTest.getName());
        assertEquals(1, storeTest.getItems().size());
        assertTrue(storeTest.getLoyalCustomer().isEmpty());
        assertTrue(storeTest.getTransactions().isEmpty());
    }

    @Test
    void receiveNewStockTest() {
        storeTest.restockItem(itemTest2);

        assertEquals(2, storeTest.getItems().size());
        assertTrue(storeTest.getItems().containsValue(itemTest1));
        assertTrue(storeTest.getItems().containsValue(itemTest2));

    }

    @Test
    void receiveExistStockTest() {
        storeTest.restockItem(itemTest1);
        assertEquals(1, storeTest.getItems().size());
        assertTrue(storeTest.getItems().containsValue(itemTest1));
        assertEquals(20, storeTest.getItems().get(1).getTotalQuantity());
    }

    @Test
    void sellStockTest() {
        List<Item> soldItems = new ArrayList<>();
        soldItems.add(itemTest1);

        storeTest.sellItem(1, 10, customerTest);
        assertEquals(1, storeTest.getItems().size());
        assertTrue(storeTest.getItems().containsValue(itemTest1));
        assertEquals(0, storeTest.getItems().get(1).getTotalQuantity());
        
        assertEquals(1, storeTest.getLoyalCustomer().size());
        assertTrue(storeTest.getLoyalCustomer().containsValue(customerTest));

        assertEquals(1, storeTest.getTransactions().size());
        assertEquals(customerTest, storeTest.getTransactions().get(1).getCustomer());
        assertEquals(10 * 110, storeTest.getTransactions().get(1).getTotalSales());
    }

    @Test
    void sellStockLessThan500Test() {
        List<Item> soldItems = new ArrayList<>();
        soldItems.add(itemTest1);

        storeTest.sellItem(1, 1, customerTest);
        assertEquals(1, storeTest.getItems().size());
        assertTrue(storeTest.getItems().containsValue(itemTest1));
        assertEquals(9, storeTest.getItems().get(1).getTotalQuantity());
        
        assertEquals(0, storeTest.getLoyalCustomer().size());
        assertFalse(storeTest.getLoyalCustomer().containsValue(customerTest));

        assertEquals(1, storeTest.getTransactions().size());
        assertEquals(customerTest, storeTest.getTransactions().get(1).getCustomer());
        assertEquals(1 * 110, storeTest.getTransactions().get(1).getTotalSales());
    }

    @Test
    void sellStockWithPromotion() {
        PromotionManager promotionTest = new PromotionManager(today, today.plusMonths(1), 
                                        new CategoryCondition("cat"), 0.5);
        storeTest.setPromotion(promotionTest);
        storeTest.sellItem(1, 1, customerTest);
        assertEquals(1 * 110 * 0.5, storeTest.getTransactions().get(1).getTotalSales());

        storeTest.restockItem(itemTest2);
        storeTest.setPromotion(promotionTest);
        storeTest.sellItem(2, 1, customerTest);
        assertEquals(1 * 30 * 0.5, storeTest.getTransactions().get(2).getTotalSales());

        promotionTest = new PromotionManager(today, today.plusMonths(1), new IdCondition(3), 0.5);
        storeTest.setPromotion(promotionTest);
        storeTest.sellItem(1, 1, customerTest);
        assertEquals(1 * 110, storeTest.getTransactions().get(3).getTotalSales());
    }

    @Test
    void generateRevenueTest() {
        itemTest2.receiveStock(today, 20);
        storeTest.restockItem(itemTest2);
        List<Item> soldItems = new ArrayList<>();
        soldItems.add(itemTest1);
        soldItems.add(itemTest2);

        storeTest.sellItem(1, 10, customerTest);
        storeTest.sellItem(2, 20, customerTest);
        assertEquals(20 * 30 + 10 * 110, storeTest.generateRevenue(today.minusDays(1), today.plusDays(2)));
    }

    @Test
    void generateRevenueOutOfRangeTest() {
        itemTest2.receiveStock(today, 20);
        storeTest.restockItem(itemTest2);
        List<Item> soldItems = new ArrayList<>();
        soldItems.add(itemTest1);
        soldItems.add(itemTest2);

        storeTest.sellItem(1, 10, customerTest);
        storeTest.sellItem(2, 20, customerTest);
        assertEquals(0, storeTest.generateRevenue(today.minusMonths(2), today.minusMonths(1)));

        assertEquals(0, storeTest.generateRevenue(today.plusMonths(1), today.plusMonths(2)));
    }

    @Test
    void internalTransferTest() {
        Store newStore = new Store(123, "new");

        storeTest.internalTransfer(1, 5, newStore);

        assertEquals(5, newStore.getItems().get(1).getTotalQuantity());
        assertEquals(5, storeTest.getItems().get(1).getTotalQuantity());
        
    }

    @Test
    void getExpiredItemsTest() {
        itemTest2.receiveStock(today.minusMonths(1), 20);
        storeTest.restockItem(itemTest2);

        List<Item> expItems = storeTest.getExpiredItems();

        assertEquals(1, expItems.size());
        assertTrue(expItems.contains(itemTest2));
    }

    @Test
    void getItemsNearExpirationTest() {
        List<Item> nearlyExpItems = storeTest.getNearlyExpiredItems(3);
        assertEquals(1, nearlyExpItems.size());
        assertTrue(nearlyExpItems.contains(itemTest1));

        itemTest2.receiveStock(today.plusMonths(4), 20);
        storeTest.restockItem(itemTest2);

        nearlyExpItems = storeTest.getNearlyExpiredItems(3);

        assertEquals(1, nearlyExpItems.size());
        assertTrue(nearlyExpItems.contains(itemTest1));
        assertFalse(nearlyExpItems.contains(itemTest2));
    }

    @Test
    void findCustomerTest() {
        assertEquals(null, storeTest.findCustomerByPhone(0));
        storeTest.sellItem(1, 10, customerTest);
        assertEquals(customerTest, storeTest.findCustomerByPhone(0));
        assertEquals(null, storeTest.findCustomerByPhone(1));
    }

    @Test
    void findItemByIdTest() {
        assertEquals(null, storeTest.findItemById(0));
        assertEquals(itemTest1, storeTest.findItemById(1));
    }

    @Test
    void findTransactionsByCustomerPhone() {
        assertEquals(0, storeTest.findTransactionsByCustomerPhone(0).size());
        storeTest.sellItem(1, 10, customerTest);
        assertEquals(1, storeTest.findTransactionsByCustomerPhone(0).size());
        assertEquals(0, storeTest.findTransactionsByCustomerPhone(1).size());
    }

    @Test
    void findTransactionsByDate() {
        assertEquals(0, storeTest.findTransactionsByDate(today.minusDays(1), 
                                                        today.plusDays(2)).size());
        
        HashMap<Integer, Integer> request = new HashMap<>();
        request.put(1,10);
        storeTest.sellItem(request, customerTest);
        assertEquals(1, storeTest.findTransactionsByDate(today.minusDays(1), 
                                                        today.plusDays(2)).size());
         
    }
}



