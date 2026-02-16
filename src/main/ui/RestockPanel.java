package ui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Batch;
import model.Item;
import model.Store;

/*
* Represents the restock panel
*/
@ExcludeFromJacocoGeneratedReport
public class RestockPanel extends ConsolePanel {
    private JTextField idField;
    private JTextField quantityField;
    private JTextField expDateField;
    private JTextField nameField;
    private JTextField categoryField;
    private JTextField costField;
    private JTextField priceField;


    // EFFECTS: construct the restock panel 
    public RestockPanel(Store store) {
        super(store);
        initSearchItem();
        initForm();
    }

    // MODIFIES: this
    // EFFECTS: initializes the item search
    private void initSearchItem() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        idField = new JTextField();
        idField.setPreferredSize(new Dimension(575,25));
        searchPanel.add(new JLabel("Item ID"));
        searchPanel.add(idField);
        
        ImageIcon search = new ImageIcon("./data/search.png");
        JButton searchBtn = new JButton(search);
        searchPanel.add(searchBtn);
        
        formPanel.add(searchPanel);
        searchBtn.addActionListener(e -> {
            handleSearchItem(idField);
        });
    }

    // MODIFIES: this
    // EFFECTS: renders restock UI for new item
    private void initForm() {
        JPanel general = new JPanel();

        initGeneralPanel(general);

        JPanel batch = new JPanel();
        initBatchPanel(batch);

        ImageIcon add = new ImageIcon("./data/add.png");
        JButton  addBtn = new JButton(add);
        
        formPanel.add(general);
        formPanel.add(batch);
        formPanel.add(addBtn);
        addBtn.addActionListener(e -> {
            handleRestockItem();
        });
    }

    // MODIFIES: this
    // EFFECTS: renders category, exp and quantity fields
    private void initBatchPanel(JPanel batch) {
        categoryField = new JTextField();
        categoryField.setPreferredSize(new Dimension(150,25));
        batch.add(new JLabel("Category"));
        batch.add(categoryField);

        expDateField = new JTextField();
        expDateField.setPreferredSize(new Dimension(150,25));
        batch.add(new JLabel("Exp     "));
        batch.add(expDateField);

        quantityField = new JTextField();
        quantityField.setPreferredSize(new Dimension(150,25));
        batch.add(new JLabel("Quality"));
        batch.add(quantityField);
    }

    // MODIFIES: this
    // EFFECTS: renders name, price and cost fields
    private void initGeneralPanel(JPanel general) {
        nameField = new JTextField();
        nameField.setPreferredSize(new Dimension(150,25));
        general.add(new JLabel("Name     "));
        general.add(nameField);

        priceField = new JTextField();
        priceField.setPreferredSize(new Dimension(150,25));
        general.add(new JLabel("Price   "));
        general.add(priceField);

        costField = new JTextField();
        costField.setPreferredSize(new Dimension(150,25));
        general.add(new JLabel("Cost    "));
        general.add(costField);
    }


    // MODIFIES: this
    // EFFECTS: Validates the inputs and restocks the item if they are valid.
    //          If any input is invalid, no changes are made and a warning dialog is shown.
    private void handleRestockItem() {
        
        String name = nameField.getText().trim();
        String category = categoryField.getText();
       
        try {
            int id = Integer.parseInt(idField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            double cost = Double.parseDouble(costField.getText().trim());
            LocalDate expDate = LocalDate.parse(expDateField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());
            mainStore.restockItem(new Item(id, name, category, 
                                  new Batch(expDate, quantity), price, cost));
            displayArea.setText("");
            Item curItem = mainStore.findItemById(id);
            renderItem(curItem);
            totalLabel.setText("Total: " + curItem.getTotalQuantity());
            revalidate();
            repaint();
            JOptionPane.showMessageDialog(this, "Successfully added.", 
                                        "Restock", JOptionPane.INFORMATION_MESSAGE, cart);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please try again!", 
                                        "Input error", JOptionPane.ERROR_MESSAGE, error);
        }
       
    }

    // MODIFIES: this
    // EFFECTS: handle whether the item exists in the store
    private void handleSearchItem(JTextField idField) {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            Item  curItem = mainStore.findItemById(id);
            if (curItem != null) {
                handleExsistingItem(curItem);
            } else {
                handleNewItem();
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid ID.", 
                                        "Invalid input", JOptionPane.ERROR_MESSAGE, error);
        }
    }

    // MODIFIES: this
    // EFFECTS: render new item
    private void handleNewItem() {
        displayArea.setText("");
        nameField.setText("");
        categoryField.setText("");
        costField.setText("");
        priceField.setText("");
        JOptionPane.showMessageDialog(this, "Please create a new Item", 
                                    "Not found Item", JOptionPane.INFORMATION_MESSAGE, notFound);
    }

    // MODIFIES: this
    // EFFECTS: render existing information
    private void handleExsistingItem(Item curItem) {
        String name = curItem.getName();
        String cat = curItem.getCategory();
        String cost = Double.toString(curItem.getCost());
        String price = Double.toString(curItem.getPrice());
        nameField.setText(name);
        categoryField.setText(cat);
        costField.setText(cost);
        priceField.setText(price);

        displayArea.setText("");
        renderItem(curItem);
        totalLabel.setText("Total: " + curItem.getTotalQuantity());
        revalidate();
        repaint();

    }

    
}
