package myapp;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {

    private int remainingSeconds = 0;
    private FadeTransition fadeTransition;
    
    private Label timeLabel;
    private Label errorLabel;
    private Timeline timeline;

    @Override
    public void start(Stage stage) {
        Label instructionLabel = new Label("Enter Minutes:");
        TextField inputField = new TextField();
        inputField.setMaxWidth(100);

        errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        timeLabel = new Label("00:00");
        timeLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 52));

        Button start = new Button("Start");
        Button pauseButon = new Button("Pause");
        Button reset = new Button("Reset");

        start.setOnAction(_ -> {
            String input = inputField.getText().trim();
            try {
                int minutes = Integer.parseInt(input);
                if (minutes <= 0) {
                    showError("Enter a positive number.");
                    return;
                }

                errorLabel.setText("");
                remainingSeconds = minutes * 60;
                updateTimeDisplay();
                resetAnimationState();

                if (timeline != null) {
                    timeline.stop();
                }

                timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
                    if (remainingSeconds > 0) {
                        remainingSeconds--;
                        updateTimeDisplay();
                        if (remainingSeconds == 0) {
                            if (timeline != null) {
                                timeline.stop();
                            }
                            timeLabel.setTextFill(Color.RED);
                            fadeTransition.play();
                        }
                    }
                }));
                timeline.setCycleCount(Animation.INDEFINITE);
                timeline.play();

                pauseButon.setText("Pause");

            } catch (NumberFormatException _) {
                showError("Invalid input.");
            }
        });

        pauseButon.setOnAction(_ -> {
            if (timeline == null) return;

            if (timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
                pauseButon.setText("Resume");
            } else if (timeline.getStatus() == Animation.Status.PAUSED) {
                timeline.play();
                pauseButon.setText("Pause");
            }
        });
        reset.setOnAction(_ -> {
            if (timeline != null) {
                timeline.stop();
            }
            remainingSeconds = 0;
            updateTimeDisplay();
            resetAnimationState();
            pauseButon.setText("Pause");
            errorLabel.setText("");
        });

        HBox controls = new HBox(10, start, pauseButon, reset);
        controls.setAlignment(Pos.CENTER);

        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(instructionLabel, inputField, errorLabel, timeLabel, controls);

        Scene scene = new Scene(root, 340, 260);
        stage.setTitle("Countdown Timer");
        stage.setScene(scene);
        stage.show();

        fadeTransition = new FadeTransition(Duration.seconds(0.5), timeLabel);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.1);
        fadeTransition.setAutoReverse(true);
        fadeTransition.setCycleCount(Animation.INDEFINITE);
    }

    private void updateTimeDisplay() {
        int mins = remainingSeconds / 60;
        int secs = remainingSeconds % 60;
        timeLabel.setText(String.format("%02d:%02d", mins, secs));
    }

    private void resetAnimationState() {
        fadeTransition.stop();
        timeLabel.setOpacity(1.0);
        timeLabel.setTextFill(Color.BLACK);
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}