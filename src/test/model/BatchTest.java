package model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class BatchTest {
    private Batch batchTest;
    private LocalDate dateTest;

    @BeforeEach
    void runBefore() {

        dateTest = LocalDate.now();

        batchTest = new Batch(dateTest, 100);
    }

    @Test 
    void constructorTest() {
        assertEquals(dateTest, batchTest.getExpDate());
        assertEquals(100, batchTest.getQuantity()); 
    }

    @Test
    void receiveTest() {
        batchTest.receive(50);
        assertEquals(150, batchTest.getQuantity());
    }

    @Test
    void receiveMultipleAmountTest() {
        batchTest.receive(50);
        assertEquals(150, batchTest.getQuantity());
        batchTest.receive(100);
        assertEquals(250, batchTest.getQuantity());
    }

    @Test
    void sellTest() {
        batchTest.sell(50);
        assertEquals(50, batchTest.getQuantity());
    }

    @Test
    void sellAllTest() {
        batchTest.sell(50);
        assertEquals(50, batchTest.getQuantity());
        batchTest.sell(50);
        assertEquals(0, batchTest.getQuantity());
    }

    @Test
    void isExpiredTest() {
        assertFalse(batchTest.isExpired());

        LocalDate newDate = dateTest.minusMonths(1);

        Batch newExpTest = new Batch(newDate, 100);

        assertTrue(newExpTest.isExpired());
    }

    @Test
    void isNearlyExpiredTest() {

        assertTrue(batchTest.isNearlyExpired(3));
        LocalDate newDate = dateTest.minusMonths(1);
        Batch newExpTest = new Batch(newDate, 100);

        assertFalse(newExpTest.isNearlyExpired(3));

        newDate = dateTest.plusMonths(12);
        newExpTest = new Batch(newDate, 100);

        assertFalse(newExpTest.isNearlyExpired(3));

        newDate = dateTest.plusMonths(2);
        newExpTest = new Batch(newDate, 100);

        assertTrue(newExpTest.isNearlyExpired(3));

        newDate = dateTest.plusMonths(3);
        newExpTest = new Batch(newDate, 100);

        assertTrue(newExpTest.isNearlyExpired(3));
         
    }
    
    @Test
    public void toStringTest() {
        LocalDate expDate = LocalDate.of(2025, 10, 20);
        int quantity = 50;

        Batch batch = new Batch(expDate, quantity);

        String expected = "{expDate:2025-10-20, quantity:50}";
        assertEquals(expected, batch.toString());
    }

}
