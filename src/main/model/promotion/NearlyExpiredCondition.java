package model.promotion;

import model.Item;

/**
 * NearlyExpiredCondition represents a promotion condition
 * that checks if an item is nearly expired within a given number of months.
 */
public class NearlyExpiredCondition implements EligibilityCriteria {
    private int month;

    // EFFECTS: constructs a NearlyExpiredCondition with the given number of months
    public NearlyExpiredCondition(int month) {
        this.month = month;
    }

    @Override
    public Boolean isEligible(Item item) {
        return item.isNearExpired(month);
    }

    // Setter and getter method(s)
    public int getMonth() {
        return month;
    }
}
