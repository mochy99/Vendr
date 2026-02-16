package ui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Store;
import model.Transaction;

/*
* Represents the transaction panel
*/
@ExcludeFromJacocoGeneratedReport
public class TransactionPanel extends ConsolePanel {
    private JTextField fromField;
    private JTextField toField;

    // EFFECTS: construct the restock panel 
    public TransactionPanel(Store store) {
        super(store);
        initFilterForm();
    }

    // MODIFIES: this
    // EFFECTS: initializes the date filter
    private void initFilterForm() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fromField = new JTextField();
        fromField.setPreferredSize(new Dimension(250,25));
        filterPanel.add(new JLabel("From:"));
        filterPanel.add(fromField);

        toField = new JTextField();
        toField.setPreferredSize(new Dimension(250,25));
        filterPanel.add(new JLabel("To:"));
        filterPanel.add(toField);
        
        ImageIcon search = new ImageIcon("./data/search.png");
        JButton searchBtn = new JButton(search);
        filterPanel.add(searchBtn);
        formPanel.add(new JLabel("ONLY yyyy-mm-dd"));
        formPanel.add(filterPanel);
        

        searchBtn.addActionListener(e -> {
            handleFilterTransations();
        });
    }

    // MODIFIES:
    // EFFECTS: render the transactions in the range
    private void handleFilterTransations() {
        try {
            LocalDate from = LocalDate.parse(fromField.getText().trim());
            LocalDate to = LocalDate.parse(toField.getText().trim());
            ArrayList<Transaction> transactions = mainStore.findTransactionsByDate(from, to);
            displayArea.setText("");
            for (Transaction transaction: transactions) {
                renderTransaction(transaction);
            }
            totalLabel.setText("Total: $" + mainStore.generateRevenue(from, to));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter date by yyyy-mm-dd", 
                                    "Invalid input", JOptionPane.ERROR_MESSAGE, error);
        }
    }



}
