package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Batch;
import model.Item;
import model.Store;
import model.Transaction;

/*
* Represents the console panel
*/
@ExcludeFromJacocoGeneratedReport
public class ConsolePanel extends JPanel {
    protected JPanel formPanel;
    protected JTextArea displayArea;
    protected JPanel summaryPanel;
    protected JLabel totalLabel;
    protected ImageIcon search;
    protected ImageIcon add;
    protected ImageIcon cart;
    protected ImageIcon error;
    protected ImageIcon check;
    protected ImageIcon notFound;
    protected Store mainStore;


    // EFFECTS: construct the console 
    public ConsolePanel(Store store) {
        mainStore = store;
        setBackground(Color.WHITE);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(800,700));
        search = new ImageIcon("./data/search.png");
        add = new ImageIcon("./data/add.png");
        cart = new ImageIcon("./data/cart.png");
        error = new ImageIcon("./data/error.png");
        check = new ImageIcon("./data/check.png");
        notFound = new ImageIcon("./data/notfound.png");

        formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formPanel.setAlignmentX(LEFT_ALIGNMENT);
        add(formPanel);

        initDisplayArea();
        initSummary();
        
    }
    
    // MODIFIES: this
    // EFFECTS: generate the display area
    private void initDisplayArea() {
        displayArea = new JTextArea(25, 30);
        displayArea.setEditable(false);

        JScrollPane scroll = new JScrollPane(displayArea);
        scroll.setAlignmentX(LEFT_ALIGNMENT);

        JPanel logPanel = new JPanel();
        logPanel.setLayout(new BoxLayout(logPanel, BoxLayout.Y_AXIS));
        logPanel.setAlignmentX(LEFT_ALIGNMENT);

        logPanel.add(scroll);  

        add(logPanel);
    }

    // MODIFIES: this
    // EFFECTS: generate the summary panel
    private void initSummary() {
        summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalLabel = new JLabel();
        totalLabel.setText("Total: ");

        totalLabel.setFont(new Font("Arial", Font.BOLD, 24));   
        totalLabel.setPreferredSize(new Dimension(700,50));

        summaryPanel.add(totalLabel);

        summaryPanel.setAlignmentX(LEFT_ALIGNMENT);
        add(summaryPanel);
    }

    // MODIFIES: this
    // EFFECTS: render list of transactions in display area
    protected void renderTransaction(Transaction transaction) {
        displayArea.append("Date: " + transaction.getDate().toString() + "\t\t");
        displayArea.append("ID: " + transaction.getId() + "\n");
        
        displayArea.append("Customer: " + transaction.getCustomer().getName() + "\t\t");
        displayArea.append("Phone: " + transaction.getCustomer().getPhone() + "\n");
        renderHeader(displayArea);
        for (Item item: transaction.getItems()) {
            renderItem(displayArea, item);
        }
        displayArea.append("Total: " + transaction.getTotalSales());
        displayArea.append("\n\n");
    }

    // MODIFIES: this
    // EFFECTS: render list of items in display area
    protected void renderItem(JTextArea displayArea, Item item) {
        String line = String.format("%-10s %-20s %-10d %-10.2f %-10.2f\n",
                item.getId(),
                item.getName(),
                item.getTotalQuantity(),
                item.getPrice(),
                item.getPrice() * item.getTotalQuantity());

        displayArea.append(line);
    }

    // MODIFIES: this
    // EFFECTS: render list of items in display area
    protected void renderItem(Item curItem) {
        displayArea.append("ID: " + curItem.getId() + "\n");
        displayArea.append("Name: " + curItem.getName() + "\t");
        displayArea.append("Category: " + curItem.getCategory() + "\n");
        displayArea.append("Cost: " + curItem.getCost() + "\t\t");
        displayArea.append("Price: " + curItem.getPrice() + "\n");
        displayArea.append("Quantity" + "\t\t" + "Expire Date" + "\n");
        
        for (Batch batch: curItem.getBatches()) {
            String exp = batch.getExpDate().toString();
            String quantity = Integer.toString(batch.getQuantity());
            displayArea.append(quantity + "\t\t" + exp + "\n");
        }

        displayArea.append("\n\n");
    }

    // MODIFIES: this
    // EFFECTS: render header above list of items in display area
    protected void renderHeader(JTextArea displayArea) {
        displayArea.append(String.format(
                "%-10s %-20s %-10s %-10s %-10s\n",
                "ID", "Name", "Qty", "Price", "Total"
        ));
        displayArea.append("--------------------------------------------------\n");
    }

   

}
