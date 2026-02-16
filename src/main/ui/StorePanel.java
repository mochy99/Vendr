package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.HashMap;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Store;

/*
* Represents the store panel
*/
@ExcludeFromJacocoGeneratedReport
public class StorePanel extends JPanel {
    protected static final int WIDTH = 1200;
    protected static final int HEIGHT = 800;
    private MenuPanel menuPanel;
    private ConsolePanel consolePanel;
    private Store mainStore;
    private HashMap<Integer, Store> stores;
    

    // EFEFECTS: construct the store panel with given store
    public StorePanel(Store store, HashMap<Integer, Store> stores) {
        this.mainStore = store;
        this.stores = stores;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.GRAY);

        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new GridLayout(2, 1)); 
        topPanel.setBackground(Color.LIGHT_GRAY);
        topPanel.add(new JLabel("Name: " + store.getName()));
        topPanel.add(new JLabel("ID: " + store.getId()));

      
        add(topPanel, BorderLayout.NORTH);
        menuPanel = new MenuPanel(WIDTH, HEIGHT, this, mainStore, stores);
        add(menuPanel, BorderLayout.WEST);
        consolePanel = new SellPanel(mainStore);
        add(consolePanel, BorderLayout.EAST);

    }

    // EFEFECTS: construct the store panel with given stores
    @SuppressWarnings("methodlength")
    public StorePanel(HashMap<Integer, Store> stores) {
        this.stores = stores;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.GRAY);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JTextField idField = new JTextField(15);
        idField.setMaximumSize(new Dimension(200, 25));
        idField.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField nameTextField = new JTextField(15);
        nameTextField.setMaximumSize(new Dimension(200, 25));
        nameTextField.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel idLabel = new JLabel("ID:");
        idLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton addBtn = new JButton("Add");
        addBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(idLabel);
        add(idField);
        add(nameLabel);
        add(nameTextField);
        add(addBtn);
        addBtn.addActionListener(e -> {
            handleAddNewStore(idField, nameTextField);
        });
        
    }
    
    // MODIFIES: this
    // EFFECTS: handle generate new store
    private void handleAddNewStore(JTextField idField, JTextField nameTextField) {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameTextField.getText().trim();
            if (stores.containsKey(id)) {
                ImageIcon notFound = new ImageIcon("./data/notfound.png");
                JOptionPane.showMessageDialog(this, "There no exists store' ID",
                                            "Invalid ID", JOptionPane.ERROR_MESSAGE, notFound);   
            } else {
                Store newStore = new Store(id, name);
                stores.put(id, newStore);
                this.mainStore = newStore;
                JTabbedPane tabPane = (JTabbedPane) getParent();

                tabPane.remove(this);
                tabPane.addTab(mainStore.getName(), new StorePanel(newStore, stores));
                tabPane.addTab("+", new StorePanel(stores));
                revalidate();
                repaint();
            }
        } catch (NumberFormatException ex) {
            ImageIcon error = new ImageIcon("./data/error.png");
            JOptionPane.showMessageDialog(this, "Please enter a valid phone number.",
                                        "Input error", JOptionPane.ERROR_MESSAGE, error);        
        }
    }

    
    // MODIFIES: this
    // EFFECTS: replaces the current console panel with new panel
    public void setConsolePanel(ConsolePanel panel) {
        if (consolePanel != null) {
            remove(consolePanel);
        }
        consolePanel = panel;
        add(consolePanel, BorderLayout.EAST);
        revalidate();
        repaint();
    }
}
