package model.promotion;

import model.Item;

/**
 * PriceCondition represents a promotion condition 
 * that checks if an item's price falls within a specific range.
 */
public class PriceCondition implements EligibilityCriteria {
    private int lowest;
    private int highest;

    // EFFECTS: constructs a PriceCondition with the given lowest and highest price
    public PriceCondition(int lowest, int highest) {
        this.lowest = lowest;
        this.highest = highest;
    }

    @Override
    public Boolean isEligible(Item item) {
        double price = item.getPrice();
        return price >= lowest && price <= highest;
    }

    // Setter and getter method(s)
    public int getLowest() {
        return lowest;
    }

    public int getHighest() {
        return highest;
    }

}
