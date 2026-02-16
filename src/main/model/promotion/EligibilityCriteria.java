package model.promotion;

import model.Item;

public interface EligibilityCriteria {
    // EFFECTS: Checks whether the given item satisfies the specific condition
    Boolean isEligible(Item item);
}
