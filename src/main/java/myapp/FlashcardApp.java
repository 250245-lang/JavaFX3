package myapp;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FlashcardApp extends Application {

    private ArrayList<String[]> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean showingQuestion = true;

    private Label indexLabel;
    private Label mainLabel;

    @Override
    public void start(Stage stage) {
        loadCards();

        if (cards.isEmpty()) {
            VBox errorLayout = new VBox(new Label("No cards found. Add cards to cards.txt and restart."));
            errorLayout.setAlignment(Pos.CENTER);
            stage.setScene(new Scene(errorLayout, 480, 300));
            stage.setTitle("Flashcard App - No Cards");
            stage.show();
            return;
        }

        indexLabel = new Label();
        indexLabel.setFont(Font.font("System", 12));

        mainLabel = new Label();
        mainLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        mainLabel.setWrapText(true);
        mainLabel.setTextAlignment(TextAlignment.CENTER);
        mainLabel.setAlignment(Pos.CENTER);
        mainLabel.setPrefSize(400, 150);
        mainLabel.setMaxWidth(Double.MAX_VALUE);

        Button prevBtn = new Button("Previous");
        Button flipBtn = new Button("Flip");
        Button nextBtn = new Button("Next");

        prevBtn.setOnAction(e -> {
            currentIndex = (currentIndex - 1 + cards.size()) % cards.size();
            showingQuestion = true;
            updateView();
        });

        flipBtn.setOnAction(e -> {
            showingQuestion = !showingQuestion;
            updateView();
        });

        nextBtn.setOnAction(e -> {
            currentIndex = (currentIndex + 1) % cards.size();
            showingQuestion = true;
            updateView();
        });

        HBox controls = new HBox(10, prevBtn, flipBtn, nextBtn);
        controls.setAlignment(Pos.CENTER);

        VBox root = new VBox(16, indexLabel, mainLabel, controls);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        updateView();

        Scene scene = new Scene(root, 480, 300);
        stage.setTitle("Flashcard Study App");
        stage.setScene(scene);
        stage.show();
    }

    private void loadCards() {
        try {
            List<String> lines = Files.readAllLines(Paths.get("cards.txt"));
            for (String line : lines) {
                if (line.contains("|")) {
                    String[] parts = line.split("\\|", 2);
                    if (parts.length == 2) {
                        cards.add(parts);
                    }
                }
            }
        } catch (IOException _) {
        }
    }

    private void updateView() {
        String[] currentCard = cards.get(currentIndex);
        indexLabel.setText(String.format("Card %d / %d", currentIndex + 1, cards.size()));

        if (showingQuestion) {
            mainLabel.setText(currentCard[0]);
            mainLabel.setStyle("-fx-background-color: lightblue; -fx-padding: 20; -fx-background-radius: 10;");
        } else {
            mainLabel.setText(currentCard[1]);
            mainLabel.setStyle("-fx-background-color: lightgreen; -fx-padding: 20; -fx-background-radius: 10;");
        }
    }
}