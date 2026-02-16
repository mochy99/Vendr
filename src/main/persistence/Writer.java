package persistence;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Collection;

import org.json.JSONArray;
import org.json.JSONObject;

import model.Store;
import model.event.Event;
import model.event.EventLog;

public class Writer {
    private static final int TAB = 4;
    private PrintWriter writer;
    private String destination;

    // EFFECTS: constructs writer to write to destination file
    public Writer(String destination) {
        this.destination = destination;
    }

    // MODIFIES: this
    // EFFECTS: opens writer; throws FileNotFoundException if destination file cannot
    // be opened for writing
    public void open() throws FileNotFoundException {
        writer = new PrintWriter(new File(destination));
    }

    // MODIFIES: this
    // EFFECTS: writes JSON representation of store to file
    public void write(Collection<Store> stores) {
        JSONArray jsonArray = new JSONArray();
        for (Store store : stores) {
            jsonArray.put(store.toJson());
        }

        JSONObject json = new JSONObject();
        json.put("stores", jsonArray);
        saveToFile(json.toString(TAB));
        for (Event event : EventLog.getInstance()) {
            System.out.println(event.toString());
        }
        
    }

    // MODIFIES: this
    // EFFECTS: closes writer
    public void close() {
        writer.close();
    }

    // MODIFIES: this
    // EFFECTS: writes string to file
    private void saveToFile(String json) {
        writer.print(json);
    }
}
