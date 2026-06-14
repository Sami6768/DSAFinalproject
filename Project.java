import javax.swing.*;
import javax.swing.event.*;
import java.io.*;
import java.util.*;

public class Project {

    public static void loadData(String file, HashMap<String, String> data, java.util.List<String> keywords) {
        try (BufferedReader br = new BufferedReader(new FileReader(new File(file)))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] arr = line.split(":");
                if (arr.length >= 2) {
                    data.put(arr[0].trim(), arr[1].trim());
                    keywords.add(arr[0].trim());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        HashMap<String, String> data = new HashMap<>();
        java.util.List<String> keywords = new ArrayList<>();
        String filePath = "C:\\Users\\samiullah\\IdeaProjects\\untitled\\src\\Data.txt";
        loadData(filePath, data, keywords);

        JFrame frame = new JFrame("Mock Search Engine");
        frame.setSize(400, 600);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JTextField search = new JTextField();
        search.setBounds(10, 5, 370, 30);

        JButton searchButton = new JButton("Search");
        searchButton.setBounds(150, 40, 100, 30);

        JTextArea resultsArea = new JTextArea();
        resultsArea.setBounds(10, 300, 360, 250);
        resultsArea.setText("Results:");
        resultsArea.setEditable(false);
        resultsArea.setFocusable(false);


        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> suggestionList = new JList<>(listModel);
        JScrollPane suggestionPane = new JScrollPane(suggestionList);
        suggestionPane.setBounds(10, 80, 370, 200);


        search.getDocument().addDocumentListener(new DocumentListener() {
            private void updateSuggestions() {
                String text = search.getText().trim().toLowerCase();
                listModel.clear();
                if (!text.isEmpty()) {
                    for (String keyword : keywords) {
                        if (keyword.toLowerCase().startsWith(text)) {
                            listModel.addElement(keyword);
                        }
                    }
                }
            }
            public void insertUpdate(DocumentEvent e) { updateSuggestions(); }
            public void removeUpdate(DocumentEvent e) { updateSuggestions(); }
            public void changedUpdate(DocumentEvent e) { updateSuggestions(); }
        });


        suggestionList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = suggestionList.getSelectedValue();
                if (selected != null && data.containsKey(selected)) {
                    resultsArea.setText("\n" + data.get(selected));
                }
            }
        });

        searchButton.addActionListener(e -> {
            String query = search.getText().trim().toLowerCase();
            StringBuilder results = new StringBuilder();

            for (Map.Entry<String, String> entry : data.entrySet()) {
                if (entry.getKey().toLowerCase().contains(query) ||
                        entry.getValue().toLowerCase().contains(query)) {
                    results.append(entry.getKey())
                            .append(" * ")
                            .append(entry.getValue())
                            .append("\n");
                }
            }

            if (results.length() == 0) {
                resultsArea.setText("No results found for: " + query);
            } else {
                resultsArea.setText(results.toString());
            }
        });

        frame.add(search);
        frame.add(searchButton);
        frame.add(resultsArea);
        frame.add(suggestionPane);

        frame.setVisible(true);
    }
}
