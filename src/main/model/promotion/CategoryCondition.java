package model.promotion;

import model.Item;

/**
 * CategoryCondition represents a promotion condition 
 * that checks if an item belongs to a specific category.
 */
public class CategoryCondition implements EligibilityCriteria {
    private String category;

    // EFFECTS: constructs a CategoryCondition with the given category
    public CategoryCondition(String category) {
        this.category = category;
    }

    @Override
    public Boolean isEligible(Item item) {
        return item.getCategory().equals(category);
    }

    // Setter and getter method(s)
    public String getCategory() {
        return category;
    }

}
