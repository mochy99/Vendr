package model;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.util.PriorityQueue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class ItemTest {
    Item itemTest;
    PriorityQueue<Batch> batches;
    LocalDate today;
    LocalDate expiredDate;
    LocalDate futureDate;
    
    @BeforeEach
    void runBefore() {
        today = LocalDate.now();
        batches = new PriorityQueue<>();
        batches.add(new Batch(today, 90));

        itemTest = new Item(123, "name", "test", new Batch(today, 90), 100, 110);
    }

    @Test
    void constructorTest() {
        assertEquals(123, itemTest.getId());
        itemTest.setName("newName");
        assertEquals("newName", itemTest.getName());
        itemTest.setCategory("new");
        assertEquals("new", itemTest.getCategory());
        
        assertEquals(1, itemTest.getBatches().size());
        assertEquals(90, itemTest.getTotalQuantity());
        itemTest.setCost(100.0);
        assertEquals(100, itemTest.getCost());
        itemTest.setPrice(150.0);
        assertEquals(150, itemTest.getPrice());
    }

    @Test 
    void receiveSameBatchStockTest() {
        itemTest.receiveStock(today, 50);
        assertEquals(1, itemTest.getBatches().size());
        assertEquals(90 + 50, itemTest.getTotalQuantity());
    }

    @Test
    void receiveEarlyBatchStockTest() {
        expiredDate = today.minusMonths(2);
        itemTest.receiveStock(expiredDate, 100);
        assertEquals(2, itemTest.getBatches().size());
        assertEquals(190, itemTest.getTotalQuantity());
        assertEquals(expiredDate, itemTest.getBatches().peek().getExpDate());
        assertEquals(100, itemTest.getBatches().peek().getQuantity());
    }

    @Test
    void receiveLaterBatchStockTest() {
        futureDate = today.plusMonths(2);
        itemTest.receiveStock(futureDate, 100);
        assertEquals(2, itemTest.getBatches().size());
        assertEquals(190, itemTest.getTotalQuantity());
        assertEquals(today, itemTest.getBatches().peek().getExpDate());
        assertEquals(90, itemTest.getBatches().peek().getQuantity());
    }

    @Test 
    void sellStockTest() {
        Item soldItem = itemTest.sellItem(50);
        assertEquals(123, soldItem.getId());
        assertEquals("name", soldItem.getName());
        assertEquals("test", soldItem.getCategory());
        assertEquals(today, soldItem.getBatches().peek().getExpDate());
        assertEquals(50, soldItem.getTotalQuantity());
        assertEquals(110, soldItem.getCost());
        assertEquals(100, soldItem.getPrice());

        assertEquals(40, itemTest.getTotalQuantity());
        assertEquals(today, itemTest.getBatches().peek().getExpDate());
    }

    @Test 
    void sellAllStockTest() {
        Item soldItem = itemTest.sellItem(90);
        assertEquals(today, soldItem.getBatches().peek().getExpDate());
        assertEquals(90, soldItem.getTotalQuantity());

        assertTrue(itemTest.getBatches().isEmpty());
    }

    @Test
    void sellTwoBatchesTest() {
        futureDate = today.plusMonths(2);
        itemTest.receiveStock(futureDate, 100);
        Item soldItem = itemTest.sellItem(100);
        assertEquals(100, soldItem.getTotalQuantity());
        assertEquals(today, soldItem.getBatches().peek().getExpDate());
        assertEquals(90, soldItem.getBatches().peek().getQuantity());

        assertEquals(90, itemTest.getTotalQuantity());
        assertEquals(futureDate, itemTest.getBatches().peek().getExpDate());
    }

    @Test
    void sellExpiredTest() {
        expiredDate = today.minusMonths(2);
        itemTest.receiveStock(expiredDate, 1);

        Item soldItem = itemTest.sellItem(50);
        assertEquals(today, soldItem.getBatches().peek().getExpDate());
        assertEquals(50, soldItem.getTotalQuantity());

        assertEquals(1 + 90 - 50, itemTest.getTotalQuantity());
        assertEquals(expiredDate, itemTest.getBatches().peek().getExpDate());
        assertEquals(1, itemTest.getBatches().peek().getQuantity());
    }

    @Test
    void sellItemWithPromotion() {
        itemTest.setDiscount(0.5);
        Item soldItem = itemTest.sellItem(50);
        assertEquals(100 * 0.5, soldItem.getPrice());
    }

    @Test 
    void isExpiredTest() {
        assertFalse(itemTest.isExpired()); 

        expiredDate = today.minusMonths(2);
        itemTest.receiveStock(expiredDate, 100);
        assertTrue(itemTest.isExpired()); 
    }


    @Test
    void isNearExpiredTest() {
        assertTrue(itemTest.isNearExpired(3)); 
        itemTest.sellItem(90);
        
        futureDate = today.plusMonths(12);
        itemTest.receiveStock(futureDate, 100);
        assertFalse(itemTest.isNearExpired(3));

        expiredDate = today.plusMonths(2);
        itemTest.receiveStock(expiredDate, 100);
        assertTrue(itemTest.isNearExpired(3)); 
 
    }

    @Test
    void testToString() {
        PriorityQueue<Batch> batches = new PriorityQueue<>();
        Batch batch1 = new Batch(LocalDate.of(2025, 10, 20), 50);
        Batch batch2 = new Batch(LocalDate.of(2025, 11, 15), 30);
        batches.add(batch1);
        batches.add(batch2);


        Item item = new Item(1, "test", "test", batches, 10.0, 5.0);

        StringBuilder batchesStr = new StringBuilder("[");
        batchesStr.append(batch1.toString()).append(" ").append(batch2.toString());
        batchesStr.append(" ]");

        String expected = "{id:1, name:test, category:test, batches:" 
                          + batchesStr + ", price:10.0, cost:5.0}";

        assertEquals(expected, item.toString());
    }

    

}
