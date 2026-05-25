package basecalc;

import javax.swing.DefaultListModel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistoryManager {

    private final DefaultListModel<String> model = new DefaultListModel<>();

    public void addHistory(String op, String result) {
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        model.insertElementAt(timestamp + "  │  " + op + "  =  " + result, 0);
    }

    public void removeEntry(int index) {
        if (index >= 0 && index < model.size()) {
            model.remove(index);
        }
    }

    public void clear() {
        model.clear();
    }

    public DefaultListModel<String> getModel() {
        return model;
    }
}