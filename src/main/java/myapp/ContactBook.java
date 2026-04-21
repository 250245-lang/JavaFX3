package myapp;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

public class ContactBook extends Application {
    private Stage stage;
    private Scene scene1, scene2;
    private ListView<String> listView;
    private Label errorLabel1, errorLabel2;
    private final String FILE_PATH = "contacts.txt";

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.stage.setTitle("Mini Contact Book");

        errorLabel1 = new Label();
        errorLabel1.setStyle("-fx-text-fill: red;");
        errorLabel2 = new Label();
        errorLabel2.setStyle("-fx-text-fill: red;");

        createScene1();
        createScene2();

        stage.setScene(scene1);
        stage.show();

        loadContacts();
    }

    private void createScene1() {
        listView = new ListView<>();
        
        Button addNewBtn = new Button("Add New");
        addNewBtn.setOnAction(e -> {
            errorLabel2.setText("");
            stage.setScene(scene2);
        });

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setOnAction(e -> deleteSelected());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadContacts());

        HBox buttonBox = new HBox(10, addNewBtn, deleteBtn, refreshBtn);
        buttonBox.setAlignment(Pos.CENTER);

        VBox layout = new VBox(15, new Label("Contact List"), listView, buttonBox, errorLabel1);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.TOP_CENTER);

        scene1 = new Scene(layout, 480, 380);
    }

    private void createScene2() {
        GridPane gridPane = new GridPane();
        gridPane.setPadding(new Insets(20));
        gridPane.setVgap(15);
        gridPane.setHgap(10);
        gridPane.setAlignment(Pos.CENTER);

        TextField nameField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();

        gridPane.add(new Label("Name:"), 0, 0);
        gridPane.add(nameField, 1, 0);
        gridPane.add(new Label("Phone:"), 0, 1);
        gridPane.add(phoneField, 1, 1);
        gridPane.add(new Label("Email:"), 0, 2);
        gridPane.add(emailField, 1, 2);

        Button saveBtn = new Button("Save");
        saveBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                errorLabel2.setText("Error: All fields are required!");
            } else {
                saveContact(name, phone, email);
                nameField.clear();
                phoneField.clear();
                emailField.clear();
                loadContacts();
                stage.setScene(scene1);
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> {
            nameField.clear();
            phoneField.clear();
            emailField.clear();
            loadContacts();
            stage.setScene(scene1);
        });

        HBox actionButtons = new HBox(10, saveBtn, cancelBtn);
        actionButtons.setAlignment(Pos.CENTER);
        gridPane.add(actionButtons, 1, 3);
        gridPane.add(errorLabel2, 0, 4, 2, 1);

        scene2 = new Scene(gridPane, 480, 380);
    }

    private void loadContacts() {
        errorLabel1.setText("");
        ObservableList<String> items = FXCollections.observableArrayList();
        File file = new File(FILE_PATH);
        
        if (!file.exists()) {
            listView.setItems(items);
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    items.add(parts[0] + " --- " + parts[1] + "@" + parts[2]);
                }
            }
            listView.setItems(items);
        } catch (IOException e) {
            errorLabel1.setText("IO Error reading file: " + e.getMessage());
        }
    }

    private void saveContact(String name, String phone, String email) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
            bw.write(name + "|" + phone + "|" + email);
            bw.newLine();
        } catch (IOException e) {
            errorLabel2.setText("IO Error saving: " + e.getMessage());
        }
    }

    private void deleteSelected() {
        String selectedLine = listView.getSelectionModel().getSelectedItem();
        if (selectedLine == null) {
            errorLabel1.setText("Please select a contact to delete.");
            return;
        }

        try {
            String[] parts = selectedLine.split(" --- ");
            String name = parts[0];
            String[] subParts = parts[1].split("@",2);
            String phone = subParts[0];
            String email = subParts[1];
            String lineToDelete = name + "|" + phone + "|" + email;

            List<String> lines = Files.readAllLines(Paths.get(FILE_PATH));
            List<String> remainingLines = lines.stream()
                    .filter(line -> !line.equals(lineToDelete))
                    .collect(Collectors.toList());

            Files.write(Paths.get(FILE_PATH), remainingLines);
            loadContacts();
        } catch (IOException e) {
            errorLabel1.setText("IO Error deleting: " + e.getMessage());
        } catch (Exception e) {
            errorLabel1.setText("Error: Could not parse selected item.");
        }
    }
}
