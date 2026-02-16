package ui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Store;
import model.promotion.CategoryCondition;
import model.promotion.EligibilityCriteria;
import model.promotion.IdCondition;
import model.promotion.NearlyExpiredCondition;
import model.promotion.PriceCondition;
import model.promotion.PromotionManager;

/*
* Represents the promotion panel
*/
@ExcludeFromJacocoGeneratedReport
public class PromotionPanel  extends ConsolePanel {
    private JTextField fromField;
    private JTextField toField;
    private JComboBox<String> typeBox;
    private JTextField discountField;
    private JTextField firstField;
    private JTextField secondField;
    private JLabel firstLabel;
    private JLabel secondLabel;


    // EFFECTS: construct the promotion panel 
    public PromotionPanel(Store store) {
        super(store);
        initFilterForm();
        initDisplayArea();
        totalLabel.setText("");
    }

    // MODIFIES: this
    // EFFECTS: initializes the promotion program
    private void initFilterForm() {
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        initDatePanel(datePanel);

        JPanel categoryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        initCategoryPanel(categoryPanel);

        JButton searchBtn = new JButton("Apply");
        
        formPanel.add(datePanel);
        formPanel.add(categoryPanel);
        formPanel.add(searchBtn);
        

        searchBtn.addActionListener(e -> {
            handleNewPromotion();
        });

        typeBox.addActionListener(e -> {
            handleTypeOfPromotion();
        });

    }

    // MODIFIES: this
    // EFFECTS: initializes the category panel
    private void initCategoryPanel(JPanel categoryPanel) {
        ArrayList<String> type = new ArrayList<>(
                Arrays.asList("Price", "Category", "ID", "Best Before")
        );
        typeBox = new JComboBox<>(type.toArray(new String[0]));
        typeBox.setPreferredSize(new Dimension(150, 25));
        categoryPanel.add(new JLabel("By:   "));
        categoryPanel.add(typeBox);
        
        firstField = new JTextField();
        firstField.setPreferredSize(new Dimension(150,25));
        firstLabel = new JLabel("Minimum: $");
        categoryPanel.add(firstLabel);
        categoryPanel.add(firstField);

        secondField = new JTextField();
        secondField.setPreferredSize(new Dimension(150,25));
        secondLabel = new JLabel("Maximum: $");
        categoryPanel.add(secondLabel);
        categoryPanel.add(secondField);
    }

    // MODIFIES: this
    // EFFECTS: initializes the date panel
    private void initDatePanel(JPanel datePanel) {
        fromField = new JTextField();
        fromField.setPreferredSize(new Dimension(150,25));
        datePanel.add(new JLabel("Start:"));
        datePanel.add(fromField);

        toField = new JTextField();
        toField.setPreferredSize(new Dimension(150,25));
        datePanel.add(new JLabel("End:"));
        datePanel.add(toField);

        discountField = new JTextField();
        discountField.setPreferredSize(new Dimension(150,25));
        datePanel.add(new JLabel("Discount"));
        datePanel.add(discountField);
    }

    // MODIFIES: this
    // EFFECTS: handle when user choose type of promotion
    private void handleTypeOfPromotion() {
        String selected = (String) typeBox.getSelectedItem();

        if (selected != "Price") {
            secondField.setVisible(false);
            secondLabel.setVisible(false);
            firstLabel.setText(selected + ": ");
        } else {
            secondField.setVisible(true);
            secondLabel.setVisible(true);
        }
        revalidate();
        repaint();
    }

    // MODIFIES: this
    // EFFECTS: Sets a new promotion for the store; if the inputs are invalid, shows a warning dialog.
    private void handleNewPromotion() {
        try {
            LocalDate from = LocalDate.parse(fromField.getText().trim());
            LocalDate to = LocalDate.parse(toField.getText().trim());
            String selected = (String) typeBox.getSelectedItem();
            double discount = Double.parseDouble(discountField.getText().trim());

            EligibilityCriteria promotion = handleSelected(selected);
            PromotionManager newPromotion = new PromotionManager(from, to, promotion, discount);
            mainStore.setPromotion(newPromotion);
            JOptionPane.showMessageDialog(this, "New promotion has been added", 
                                        "Success", JOptionPane.INFORMATION_MESSAGE, check);
            initDisplayArea();
            revalidate();
            repaint();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Inputs are invalid. Please try again!", 
                                        "Input error", JOptionPane.ERROR_MESSAGE, error);
        }
        
    }

    // MODIFIES: this
    // EFFECTS: Returns the appropriate promotion based on the given user input.
    private EligibilityCriteria handleSelected(String selected) {
        EligibilityCriteria promotion;
        switch (selected.toLowerCase()) {
            case "price":
                int  min = Integer.parseInt(firstField.getText().trim());
                int  max = Integer.parseInt(secondField.getText().trim());
                promotion = new PriceCondition(min, max);
                break;
            case "category":
                String category = firstField.getText().trim().toLowerCase();
                promotion = new CategoryCondition(category);
                break;
            case "id":
                int  id = Integer.parseInt(firstField.getText().trim());
                promotion = new IdCondition(id);
                break;
            default:
                int  month = Integer.parseInt(firstField.getText().trim());
                promotion = new NearlyExpiredCondition(month);
                break;
        }
        return promotion;
    }

    // MODIFIES: this
    // EFFECTS: initializes the current promotion program in the log
    private void initDisplayArea() {
        PromotionManager promotion = mainStore.getPromotion();
 
        String isActive;

        String type = promotion.getCriteria().getClass().getSimpleName();

        String typeName;

        if (type.equals("CategoryCondition")) {
            typeName = "Promotion Category";
        } else if (type.equals("IdCondition")) {
            typeName = "Promotion by Product Code";
        } else if (type.equals("NearlyExpiredCondition")) {
            typeName = "Best Before Promotion";
        } else {
            typeName = "Promotion by Price Range"; 
        }

        if (promotion.isEffective()) {
            isActive = "Active";
        } else {
            isActive = "Inactive";
        }
        displayArea.setText("");
        renderPromotion(promotion, isActive, typeName);
    }

    // MODIFIES: this
    // EFFECTS: render the current promotion in display area.
    private void renderPromotion(PromotionManager promotion, String isActive, String typeName) {
        displayArea.append("-------- Promotion Program --------\n");
        displayArea.append("Type: " + typeName + "\n");
        displayArea.append("Start Date: " + promotion.getStart() + "\n");
        displayArea.append("End Date: " + promotion.getEnd() + "\n");
        displayArea.append("Active: " + isActive + "\n");
        displayArea.append("Discount: " + promotion.getDiscount() * 100 + "%\n");
    }
}
