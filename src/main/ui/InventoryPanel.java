package ui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Collection;
import java.util.HashMap;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Item;
import model.Store;

/*
* Represents the inventory panel
*/
@ExcludeFromJacocoGeneratedReport
public class InventoryPanel extends ConsolePanel {
    private HashMap<Integer, Store> stores;
    private JTextField storeIdField;
    private JTextField itemIdField;
    private JTextField quantityField;
 
    // EFFECTS: construct the inventory panel
    public InventoryPanel(Store store, HashMap<Integer, Store> stores) {
        super(store);
        this.stores = stores;
        initDisplayArea();
        initTransferForm();
        
        totalLabel.setText("");
        
    }

    // MODIFIES: this
    // EFFECTS: Initializes transfer form
    private void initTransferForm() {
        JPanel storePanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); 
        storePanel.setAlignmentX(LEFT_ALIGNMENT);

        storeIdField = new JTextField();
        storeIdField.setPreferredSize(new Dimension(620, 25));
        storePanel.add(new JLabel("Store ID:"));
        storePanel.add(storeIdField);

        JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        itemPanel.setAlignmentX(LEFT_ALIGNMENT);
        itemIdField = new JTextField();
        itemIdField.setPreferredSize(new Dimension(400, 25));
        itemPanel.add(new JLabel("Item ID: "));
        itemPanel.add(itemIdField);

        quantityField = new JTextField();
        quantityField.setPreferredSize(new Dimension(180, 25));
        itemPanel.add(new JLabel("Qty: "));
        itemPanel.add(quantityField);

        JButton transferBtn = new JButton("Transfer");
        itemPanel.add(transferBtn);
        formPanel.add(storePanel);
        formPanel.add(itemPanel);
        initFilterForm();
        transferBtn.addActionListener(e -> handleTransfer());
       
    }

    // MODIFIES: this
    // EFFECTS: Initializes filter form
    private void initFilterForm() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); 
        JTextField monthsField = new JTextField();
        monthsField.setPreferredSize(new Dimension(200, 25));
        JButton bestBeforeBtn = new JButton("Best Before");
        JButton expiredBtn = new JButton("Expired");
        filterPanel.add(monthsField);
        filterPanel.add(bestBeforeBtn);
        filterPanel.add(expiredBtn);
        formPanel.add(filterPanel);
        bestBeforeBtn.addActionListener(e -> {
            handleBestBeforeBtn(monthsField);
        });

        expiredBtn.addActionListener(e -> {
            handleExpiredBtn();
        });

    }

    // MODIFIES: this
    // EFFECTS: handle the expired button 
    private void handleExpiredBtn() {
        Collection<Item> items = mainStore.getExpiredItems();
        displayArea.setText("");
        for (Item item : items) {
            renderItem(item);
            System.out.println(item.toString());
        }
        revalidate();
        repaint();
    }

    // MODIFIES: this
    // EFFECTS: handle the best before button 
    private void handleBestBeforeBtn(JTextField monthsField) {
        try {
            int months = Integer.parseInt(monthsField.getText().trim());
            Collection<Item> items = mainStore.getNearlyExpiredItems(months);
            displayArea.setText("");
            for (Item item : items) {
                renderItem(item);
                System.out.println(item.toString());
            }
            revalidate();
            repaint();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Numeric input required.",
                                        "Input error", JOptionPane.ERROR_MESSAGE, error);
        }
    }

    // MODIFIES: this
    // EFFECTS: If the target store ID is valid and the item exists in both stores,
    //          transfers the specified quantity of the item to the target store.
    private void handleTransfer() {
        try {
            int itemId = Integer.parseInt(itemIdField.getText().trim());
            int qty = Integer.parseInt(quantityField.getText().trim());
            int storeId = Integer.parseInt(storeIdField.getText().trim());
            Store anotherStore = stores.get(storeId);
            if (anotherStore == null) {
                JOptionPane.showMessageDialog(this, "Store is not found. Please check store's ID.",
                                            "Not found", JOptionPane.ERROR_MESSAGE, notFound);
            } else if (mainStore.findItemById(itemId) == null) {
                JOptionPane.showMessageDialog(this, "Item is not found. Please check item's ID.",
                                            "Not found", JOptionPane.ERROR_MESSAGE, notFound);
            } else {
                mainStore.internalTransfer(itemId, qty, anotherStore);
                JOptionPane.showMessageDialog(this, "The item was transfered successfully.",
                                            "Transfer successfully", JOptionPane.INFORMATION_MESSAGE, cart);
            }
            
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Numeric input required.",
                                        "Input error", JOptionPane.ERROR_MESSAGE, error);
        }
    }

    // MODIFIES: this
    // EFFECTS: render all of items in display area
    private void initDisplayArea() {
        for (Item item : mainStore.getItems().values()) {
            renderItem(item);
        }
    }
}
