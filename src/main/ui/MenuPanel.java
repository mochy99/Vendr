package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import javax.swing.JButton;
import javax.swing.JPanel;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Store;

/*
* Represents the menu panel displays all of operations for a store
*/
@ExcludeFromJacocoGeneratedReport
public class MenuPanel extends JPanel {
    private JButton btn;
    private final StorePanel storePanel;
    private Store mainStore;
    private HashMap<Integer, Store> stores;

    // EFFECTS: renders all of UI components enabling user interaction
    public MenuPanel(int width, int height, StorePanel storePanel, Store mainStore, HashMap<Integer, Store> stores) {
        this.storePanel = storePanel;
        this.stores = stores;
        setPreferredSize(new Dimension(width / 3, height * 4 / 5));
        setBackground(Color.GRAY);

        ArrayList<String> features = new ArrayList<>(
                Arrays.asList("Sell", "Restock", "Transaction", "Customer", "Promotion", "Inventory")
        );
        handleUserInteraction(features);
        this.mainStore = mainStore;
    }

    // EFFECTS: handles different function when user interacts
    private void handleUserInteraction(ArrayList<String> features) {
        for (String feature : features) {
            btn = new JButton(feature);
            btn.setPreferredSize(new Dimension(200, 80));
            add(btn);
            btn.addActionListener(e -> {
                switch (feature) {
                    case "Sell": storePanel.setConsolePanel(new SellPanel(mainStore));
                        break;
                    case "Restock": storePanel.setConsolePanel(new RestockPanel(mainStore)); 
                        break;
                    case "Transaction": storePanel.setConsolePanel(new TransactionPanel(mainStore)); 
                        break;
                    case "Customer":storePanel.setConsolePanel(new CustomerPanel(mainStore)); 
                        break;
                    case "Promotion": storePanel.setConsolePanel(new PromotionPanel(mainStore)); 
                        break;
                    case "Inventory": storePanel.setConsolePanel(new InventoryPanel(mainStore, stores)); 
                        break;
                }
            });

        }
    }
     
}
