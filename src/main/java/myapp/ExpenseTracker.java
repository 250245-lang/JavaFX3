package myapp;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.*;
import java.util.Scanner;

public class ExpenseTracker extends Application {

    private TextField categoryField;
    private TextField amountField;
    private TextField noteField;
    private Label statusLabel;
    private TextArea summaryArea;

    @Override
    public void start(Stage stage) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        categoryField = new TextField();
        amountField = new TextField();
        noteField = new TextField();

        grid.add(new Label("Category:"), 0, 0);
        grid.add(categoryField, 1, 0);
        grid.add(new Label("Amount:"), 0, 1);
        grid.add(amountField, 1, 1);
        grid.add(new Label("Note:"), 0, 2);
        grid.add(noteField, 1, 2);

        Button addButton = new Button("Add Expense");
        Button showSummaryButton = new Button("Show Summary");
        Button clearButton = new Button("Clear Fields");

        statusLabel = new Label();

        addButton.setOnAction(e -> addExpense());
        showSummaryButton.setOnAction(e -> showSummary());
        clearButton.setOnAction(e -> clearFields());

        summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(200);

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(grid, addButton, showSummaryButton, clearButton, statusLabel, summaryArea);

        Scene scene = new Scene(root, 460, 420);
        stage.setTitle("Expense Tracker");
        stage.setScene(scene);
        stage.show();
        showSummary();
    }

    private void addExpense() {
        String category = categoryField.getText().trim();
        String amountStr = amountField.getText().trim();
        String note = noteField.getText().trim();

        if (category.isEmpty() || amountStr.isEmpty()) {
            statusLabel.setText("Error: Category and Amount are required.");
            statusLabel.setTextFill(Color.RED);
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter("expenses.txt", true))) {
                writer.write(category + "|" + amount + "|" + (note.isEmpty() ? " " : note));
                writer.newLine();
                statusLabel.setText("Saved!");
                statusLabel.setTextFill(Color.GREEN);
            } catch (IOException e) {
                statusLabel.setText("Error saving to file.");
                statusLabel.setTextFill(Color.RED);
            }
        } catch (NumberFormatException e) {
            statusLabel.setText("Error: Amount must be a valid number.");
            statusLabel.setTextFill(Color.RED);
        }
        showSummary();
    }

    private void showSummary() {
        File file = new File("expenses.txt");
        if (!file.exists()) {
            summaryArea.setText("No expenses recorded yet.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        double total = 0;

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split("\\|");
                if (parts.length >= 2) {
                    String category = parts[0];
                    double amount = Double.parseDouble(parts[1]);
                    String note = (parts.length > 2) ? parts[2].trim() : "";

                    sb.append(category).append(" --- $").append(String.format("%.2f", amount));
                    if (!note.isEmpty()) {
                        sb.append(" (").append(note).append(")");
                    }
                    sb.append("\n");
                    total += amount;
                }
            }
            sb.append("\nTotal: $").append(String.format("%.2f", total));
            summaryArea.setText(sb.toString());
        } catch (FileNotFoundException e) {
            summaryArea.setText("Error reading file.");
        } catch (Exception e) {
            summaryArea.setText("Error parsing file data.");
        }
    }

    private void clearFields() {
        categoryField.clear();
        amountField.clear();
        noteField.clear();
        statusLabel.setText("");
    }
}
