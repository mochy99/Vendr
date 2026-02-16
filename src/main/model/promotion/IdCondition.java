package model.promotion;

import model.Item;

/**
 * IDCondition represents a promotion condition 
 * that checks if an item has a specific ID.
 */
public class IdCondition implements EligibilityCriteria {
    private int id;

    // EFFECTS: constructs an IDCondition with the given ID
    public IdCondition(int id) {
        this.id = id;
    }

    @Override
    public Boolean isEligible(Item item) {
        return item.getId() == id;
    }

    // Setter and getter method(s)
    public int getId() {
        return id;
    }
}
