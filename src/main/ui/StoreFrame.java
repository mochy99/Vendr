package ui;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Store;
import persistence.Reader;
import persistence.Writer;

/*
* Represents the main window in which store is operated
*/
@ExcludeFromJacocoGeneratedReport
public class StoreFrame  extends JFrame {
    private StorePanel storePanel;
    private HashMap<Integer, Store> stores;

    // EFFECTS: loads saved data, creates and lays out GUI (StorePanel, JTabbedPane)
    public StoreFrame() {
        super("Vendr");
        init();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.addWindowListener(new WindowAdapter() {
            @ExcludeFromJacocoGeneratedReport
            @Override
            public void windowClosing(WindowEvent e) {
                saveData();
                System.exit(0);    
            }

           
        });
        setUndecorated(false);
        storePanel = new StorePanel(stores);
        add(storePanel);
        JTabbedPane tabs = storesTab(stores);
        add(tabs);
        pack();
        centreOnScreen();
        setVisible(true);
    }

    // MODIFIES: this
    // EFFECTS: save all changes in stores
    private void saveData() {
        Writer writer = new Writer("./data/stores.json");
        try {
            writer.open();
            writer.write(stores.values());
            writer.close();
        } catch (FileNotFoundException exp) {
            System.out.println("Cannot save file! ");
        }
    }

	// MODIFIES: this
	// EFFECTS:  location of frame is set so frame is centred on desktop
    private void centreOnScreen() {
	Dimension scrn = Toolkit.getDefaultToolkit().getScreenSize();
	setLocation((scrn.width - getWidth()) / 2, (scrn.height - getHeight()) / 2);
    }

    // MODIFIES: this
    // EFFECTS: load the current data
    private void init() {
        Reader reader = new Reader("data/stores.json");
        try {
            ArrayList<Store>  storesArray = reader.read();
            getStores(storesArray);
        } catch (IOException e) {
            System.out.println("Cannot load file! ");
        }
        
    }

    // MODIFIES: this
    // EFFECTS : get stores
    private void getStores(ArrayList<Store> storesArray) {
        stores = new HashMap<>();
        for (Store store: storesArray) {
            stores.put(store.getId(), store);
        }
    } 

    // EFFECTS: create the tab panel for all of stores 
    private JTabbedPane storesTab(HashMap<Integer, Store> stores) {
        JTabbedPane tabbedPane = new JTabbedPane();
        
        for (Store store : stores.values()) {
            tabbedPane.addTab(store.getName(), new StorePanel(store, stores));
        }

        tabbedPane.addTab("+", new StorePanel(stores));
        return tabbedPane;
    }

}
