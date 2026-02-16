package model.promotion;

import java.time.LocalDate;

import org.json.JSONObject;

import model.Item;
import persistence.Writable;

/**
 * Represents a manager that controls promotional campaigns applied to store items.
 * A PromotionManager defines a promotion with a start date, end date, and conditions 
 * determining which items are eligible for the promotion.
 */
public class PromotionManager implements Writable {
    private LocalDate start;
    private LocalDate end;
    private EligibilityCriteria criteria;
    private double discount;

    // EFFECTS: constructs a promotion manager with a specified start date, end date, 
    //          and item condition to determine promotion eligibility
    public PromotionManager(LocalDate start, LocalDate end, EligibilityCriteria criteria, double discount) {
        this.start = start;
        this.end = end;
        this.criteria = criteria;
        this.discount = discount;
    }
   
    // EFFECTS: Determines if the given item qualifies for the promotion.
    //          Returns true if the promotion applies to the given item
    public Boolean isApplied(Item item) {
        return isEffective() && criteria.isEligible(item);
    }

    // EFFECTS: Checks whether the promotion is currently effective based on the current date.
    //          Return true if today's date is within the promotion period (inclusive of start and end dates)
    public Boolean isEffective() {
        LocalDate today = LocalDate.now();
        return !today.isBefore(start) && !today.isAfter(end);
    }

    // Setter and getter method(s)
    public double getDiscount() {
        return discount;
    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public EligibilityCriteria getCriteria() {
        return criteria;
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        initJson(json);

        JSONObject criteriaJson = new JSONObject();
        initCriteriaJson(criteriaJson);

        if (criteria instanceof CategoryCondition) {
            handleCategory(criteriaJson);
        } else if (criteria instanceof IdCondition) {
            handleId(criteriaJson);
        } else if (criteria instanceof NearlyExpiredCondition) {
            handleNearlyExpired(criteriaJson);
        } else {
            handlePrice(criteriaJson);
        } 
        json.put("criteria", criteriaJson);
        return json;
    }

    // MODIFIES: criteriaJson
    // EFFECTS: initializes criteriaJson with default null values for
    //          "category", "id", "month", "lowest", and "highest"
    private void initCriteriaJson(JSONObject criteriaJson) {
        criteriaJson.put("category", JSONObject.NULL);
        criteriaJson.put("id", JSONObject.NULL);
        criteriaJson.put("month", JSONObject.NULL);
        criteriaJson.put("lowest", JSONObject.NULL);
        criteriaJson.put("highest", JSONObject.NULL);
    }

    // MODIFIES: json
    // EFFECTS: stores the promotion's start date, end date, and discount into json
    private void initJson(JSONObject json) {
        json.put("start", start.toString());
        json.put("end", end.toString());
        json.put("discount", discount);
    }

    // MODIFIES: criteriaJson
    // EFFECTS: adds "type" = "price" and fills "lowest" and "highest"
    //          with values from the PriceCondition
    private void handlePrice(JSONObject criteriaJson) {
        PriceCondition c = (PriceCondition) criteria;
        criteriaJson.put("type", "price");
        criteriaJson.put("lowest", c.getLowest());
        criteriaJson.put("highest", c.getHighest());
    }

    // MODIFIES: criteriaJson
    // EFFECTS: adds "type" = "clearance" and fills "month"
    //          with the month value from NearlyExpiredCondition
    private void handleNearlyExpired(JSONObject criteriaJson) {
        NearlyExpiredCondition c = (NearlyExpiredCondition) criteria;
        criteriaJson.put("type", "clearance");
        criteriaJson.put("month", c.getMonth());
    }

    // MODIFIES: criteriaJson
    // EFFECTS: adds "type" = "id" and fills "id"
    //          with the value from IdCondition
    private void handleId(JSONObject criteriaJson) {
        IdCondition c = (IdCondition) criteria;
        criteriaJson.put("type", "id");
        criteriaJson.put("id", c.getId());
    }

    // MODIFIES: criteriaJson
    // EFFECTS: adds "type" = "category" and fills "category"
    //          with the value from CategoryCondition
    private void handleCategory(JSONObject criteriaJson) {
        CategoryCondition c = (CategoryCondition) criteria;
        criteriaJson.put("type", "category");
        criteriaJson.put("category", c.getCategory());
    }

}
