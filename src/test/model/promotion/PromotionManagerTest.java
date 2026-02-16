package model.promotion;

import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.PriorityQueue;
import model.Batch;
import model.Item;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class PromotionManagerTest {
    Item itemTest;
    PriorityQueue<Batch> batches;
    LocalDate today;
    PromotionManager promotionTest;

    @BeforeEach
    void runBefore() {
        today = LocalDate.now();
        batches = new PriorityQueue<>();
        batches.add(new Batch(today, 90));

        itemTest = new Item(123, "name", "test", batches, 100, 110);
        promotionTest = new PromotionManager(today, today.plusMonths(1), new CategoryCondition("Snack"), 0.0);
    }

    @Test
    void constructorTest() {
        promotionTest = new PromotionManager(today, today.plusMonths(1), new CategoryCondition("Snack"), 0.0);
        assertTrue(promotionTest.isEffective());
        assertFalse(promotionTest.isApplied(itemTest));
        assertTrue(promotionTest.getDiscount() == 0);
    }

    @Test
    void isNotEffective() {
        promotionTest = new PromotionManager(today.plusDays(1), today.plusMonths(10), 
                        new CategoryCondition("Snack"), 0.0);
        assertFalse(promotionTest.isEffective());

        promotionTest = new PromotionManager(today.minusDays(10), today.minusDays(1), 
                        new CategoryCondition("Snack"), 0.0);
        assertFalse(promotionTest.isEffective());
    }


    @Test 
    void categoryConditionTest() {
        promotionTest = new PromotionManager(today, today.plusMonths(1), new CategoryCondition("Snack"), 0.0);
        assertTrue(promotionTest.isEffective());
        assertFalse(promotionTest.isApplied(itemTest));

        promotionTest = new PromotionManager(today.minusDays(10), today.minusDays(1), 
                        new CategoryCondition("Snack"), 0.0);
        assertFalse(promotionTest.isEffective());
        assertFalse(promotionTest.isApplied(itemTest));

        promotionTest = new PromotionManager(today, today.plusMonths(1), new CategoryCondition("test"), 0.0);
        assertTrue(promotionTest.isApplied(itemTest));


    }

    @Test 
    void idConditionTest() {
        promotionTest = new PromotionManager(today, today.plusMonths(1), new IdCondition(1), 0.0);
        assertFalse(promotionTest.isApplied(itemTest));

        promotionTest = new PromotionManager(today, today.plusMonths(1), new IdCondition(123), 0.0);
        assertTrue(promotionTest.isApplied(itemTest));

    }

    @Test 
    public void nearlyExpiredItemsConditionTest() {
        promotionTest = new PromotionManager(today, today.plusMonths(1), new NearlyExpiredCondition(1), 0.0);
        assertTrue(promotionTest.isApplied(itemTest));

        itemTest.sellItem(90);
        itemTest.receiveStock(today.plusMonths(10), 10);

        promotionTest = new PromotionManager(today, today.plusMonths(1), new NearlyExpiredCondition(1), 0.0);
        assertFalse(promotionTest.isApplied(itemTest));
    }

    @Test 
    void priceConditionTest() {
        promotionTest = new PromotionManager(today, today.plusMonths(1), new PriceCondition(10, 50), 0.0);
        assertFalse(promotionTest.isApplied(itemTest));
        promotionTest = new PromotionManager(today, today.plusMonths(1), new PriceCondition(110, 150), 0.0);
        assertFalse(promotionTest.isApplied(itemTest));

        promotionTest = new PromotionManager(today, today.plusMonths(1), new PriceCondition(100, 150), 0.0);
        assertTrue(promotionTest.isApplied(itemTest));

        promotionTest = new PromotionManager(today, today.plusMonths(1), new PriceCondition(90, 100), 0.0);
        assertTrue(promotionTest.isApplied(itemTest));
    }
}
