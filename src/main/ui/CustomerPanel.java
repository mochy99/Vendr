package ui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Customer;
import model.Store;
import model.Transaction;


/*
* Represents the customer panel
*/
@ExcludeFromJacocoGeneratedReport
public class CustomerPanel extends ConsolePanel {
    private JTextField customerId;
    private Customer customer;
    protected ImageIcon search;
 
    // EFFECTS: Renders UI;
    public CustomerPanel(Store mainStore) {
        super(mainStore);
        initCustomerField();
 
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
    // EFFECTS: if the customer in the store then display customer's information in the display area
    //          otherwise, pop up the
    @SuppressWarnings("methodlength")
    private void handleFindCustomer(JTextField customerId) {
        int phone;
        
        try {
            phone = Integer.parseInt(customerId.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "The phone number is not valid!",
                                        "Invalid Phone Number", JOptionPane.ERROR_MESSAGE, error);      
            return;    
        }
        
        System.out.println(mainStore.getId());
        customer = mainStore.findCustomerByPhone(phone);
        if (customer == null) {
            JOptionPane.showMessageDialog(this, "Customer is not found. Try enter another phone number again.",
                                        "Not found", JOptionPane.ERROR_MESSAGE, error);          
        }
  
        String name = customer.getName();
        displayArea.append("Customer: " + name + "\n");
        displayArea.append("Phone Number: " + Integer.toString(customer.getPhone()) + "\n\n");

        ArrayList<Transaction> transactions = mainStore.findTransactionsByCustomerPhone(phone);
        displayArea.setText("");
        double total = 0;
        for (Transaction transaction: transactions) {
            renderTransaction(transaction);
            total += transaction.getTotalSales();
            totalLabel.setText("Total: $" + total);
        }
        revalidate();
        repaint();
    }
}
