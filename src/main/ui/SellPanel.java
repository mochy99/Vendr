package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.HashMap;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.*;
import model.promotion.PromotionManager;

/*
* Represents the sell panel
*/
@ExcludeFromJacocoGeneratedReport
public class SellPanel  extends ConsolePanel {
    private JTextField customerId;
    private JTextField itemId;
    private JTextField quantity;
    private HashMap<Integer, Integer> request;
    private Customer customer;
    private double total;
    
    // EFFECTS: Renders UI;
    //          initializes empty request map and null customer.
    public SellPanel(Store mainStore) {
        super(mainStore);
        request = new HashMap<>();
        customer = null;
        this.mainStore = mainStore;
        total = 0;
    
        initCustomerField();
        initItemField();
    
        initSummary();    
    }

    // MODIFIES: this
    // EFFECTS: Initializes form panel with customer fields.
    private void initCustomerField() {
        JPanel customerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); 
        customerPanel.setAlignmentX(LEFT_ALIGNMENT);

        customerId = new JTextField();
        customerId.setPreferredSize(new Dimension(620, 25));

        ImageIcon search = new ImageIcon("./data/search.png");
        JButton findBtn = new JButton(search);

        customerPanel.add(new JLabel("#Phone:"));
        customerPanel.add(customerId); 
        customerPanel.add(findBtn);

        formPanel.add(customerPanel);
        
        findBtn.addActionListener(e -> handleFindCustomer(customerId));
    }

    // MODIFIES: this
    // EFFECTS: Initializes form panel with item fields.
    @SuppressWarnings("methodlength")
    private void initItemField() {
        JPanel itemField = new JPanel(new FlowLayout(FlowLayout.LEFT));
        itemField.setAlignmentX(LEFT_ALIGNMENT);
        itemId = new JTextField();
        itemId.setPreferredSize(new Dimension(400, 25));
        itemField.add(new JLabel("Item ID:"));
        itemField.add(itemId);

        quantity = new JTextField();
        quantity.setPreferredSize(new Dimension(180, 25));
        itemField.add(new JLabel("Qty:"));
        itemField.add(quantity);

        ImageIcon add = new ImageIcon("./data/add.png");
        JButton addBtn = new JButton(add);
        itemField.add(addBtn);

        formPanel.add(itemField);
 
        addBtn.addActionListener(e -> {
            try {
                int idText = Integer.parseInt(itemId.getText().trim());
                int qtyText = Integer.parseInt(quantity.getText().trim());
                handleAddItem(idText, qtyText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid id and quantity!",
                                             "Input error", JOptionPane.ERROR_MESSAGE, error);
            }
        });
    }

    // MODIFIES: this
    // EFFECTS: Initializes summary panel with total properties and pay button.
    private void initSummary() {
        totalLabel.setText("Total: $" + Double.toString(total));

        JButton orderBtn = new JButton("Pay");

        summaryPanel.add(totalLabel);
        summaryPanel.add(orderBtn);

        summaryPanel.setAlignmentX(LEFT_ALIGNMENT);
        add(summaryPanel);
        orderBtn.addActionListener(e -> {
            handlePlaceOrder();
        });
    }


    // MODIFIES: this
    // EFFECTS: adds the customer information to the sale log;
    //          if the customer does not exist, creates a new one
    private void handleFindCustomer(JTextField customerId) {
        int phone;
        try {
            phone = Integer.parseInt(customerId.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid phone number.",
                                         "Invalid input", JOptionPane.ERROR_MESSAGE, error);
            return;
        }
        customer = mainStore.findCustomerByPhone(phone);
        if (customer == null) {
            customer = handleCreateNewCustomer();
        }
  
        String name = customer.getName();
        displayArea.append("Customer: " + name + "\n");
        displayArea.append("Phone Number: " + Integer.toString(customer.getPhone()) + "\n\n");
        revalidate();
        repaint();
        
    }

    @SuppressWarnings("methodlength")
    // MODIFIES: this
    // EFFECTS: handle create new customer by name, email, phone
    private Customer handleCreateNewCustomer() {
        JDialog dialog = new JDialog((Frame) null, "Add new customer", true);
        dialog.setSize(600, 200);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Customer Name:"));
        JTextField nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Phone:"));
        JTextField phoneField = new JTextField();
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Email:"));
        JTextField emailField = new JTextField();
        formPanel.add(emailField);

        dialog.add(formPanel, BorderLayout.CENTER);

        final Customer[] result = new Customer[1];

        JButton addButton = new JButton("Add");
        dialog.add(addButton, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            handleAddButton(dialog, nameField, phoneField, emailField, result);
        });

        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);   

        return result[0];          
    }

    // MODIFIES: this
    // EFFECTS: handle search customer button
    private void handleAddButton(JDialog dialog, JTextField nameField, JTextField phoneField, JTextField emailField,
            final Customer[] result) {
        String name = nameField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();

        result[0] = new Customer(name, Integer.parseInt(phone), email);
        dialog.dispose();
    }

    // MODIFIES: this
    // EFFECTS: adds the item information to the sale log;
    //          if the item does not exist, pop up the warning
    @SuppressWarnings("methodlength")
    private void handleAddItem(int id, int quantity) {
        Item curItem = mainStore.findItemById(id);
        if (curItem == null) {
            JOptionPane.showMessageDialog(this, "Item was not found!",
                                            "Not found", JOptionPane.ERROR_MESSAGE, notFound);
        } else {
            request.put(id, quantity);
            displayArea.append("Item: " + curItem.getName() + "\n");
            displayArea.append("Quantity: " + quantity + "\t");
            
            PromotionManager promotion = mainStore.getPromotion();
            double price = 0;
            if (promotion.isApplied(curItem)) {
                double discount = promotion.getDiscount();
                displayArea.append("Promotion: " + Double.toString(discount * 100) + "%\t");
                price = curItem.getPrice() * (1 - discount);
                displayArea.append("Price: " + Double.toString(price) + "\n\n");
            } else {
                price = curItem.getPrice();
                displayArea.append("Price: " + Double.toString(price) + "\n\n");
            }
            total += price;
            totalLabel.setText("Total: $" + Double.toString(total));
           
            revalidate();
            repaint();
        }
    }

    // MODIFIES: this
    // EFFECTS: proccess order when user clicks the pay button
    private void handlePlaceOrder() {
        if (request.size() > 0 &&  customer != null) {
            mainStore.sellItem(request, customer);

            ImageIcon cart = new ImageIcon("./data/cart.png");

            JOptionPane.showMessageDialog(this, "The order was placed successfully",
                                        "Successfully purchased!", JOptionPane.INFORMATION_MESSAGE, cart);
        } else {
            JOptionPane.showMessageDialog(this, "Unable to process the order. Please try again!",
                                         "Error", JOptionPane.ERROR_MESSAGE, error);
        }
    }
}

