package model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.PriorityQueue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class TransactionTest {
    Transaction transactionTest;
    LocalDate dateTest;
    ArrayList<Item> items;
    Item item1;
    Item item2;
    Customer testCustomer;


    @BeforeEach
    void runBefore() {
        dateTest = LocalDate.of(2025, 10, 02);
        PriorityQueue<Batch> batches1 = new PriorityQueue<>();
        batches1.add(new Batch(dateTest, 10));

        PriorityQueue<Batch> batches2 = new PriorityQueue<>();
        batches2.add(new Batch(dateTest, 5));

        item1 = new Item(123, "name", "test", batches1, 20, 50);  
        item2 = new Item(123, "name", "test", batches2, 10, 30);  

        items = new ArrayList<>();
        items.add(item1);
        items.add(item2);

        testCustomer = new Customer("test", 123456789, "test@ubc.ca");


        transactionTest = new Transaction(123, dateTest, items, testCustomer);
    }

    @Test
    void constructorTest() {
        assertEquals(123, transactionTest.getId());              
        assertEquals(dateTest, transactionTest.getDate());
        assertEquals(items, transactionTest.getItems());
        assertEquals(testCustomer, transactionTest.getCustomer());
        assertEquals(10 * 20 + 5 * 10, transactionTest.getTotalSales());
    }

    @Test
    void toStringTest() {
        StringBuilder itemsStr = new StringBuilder();
        itemsStr.append("[").append(item1.toString()).append(" ").append(item2.toString()).append(" ]");

        String expected = "{id:123" 
                          + ", date:2025-10-2"
                          + ", items:" + itemsStr
                          + ", customer:" + testCustomer.toString()
                          + '}';
        assertEquals(expected, transactionTest.toString());
    }

}
