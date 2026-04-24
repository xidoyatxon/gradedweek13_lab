package org.example;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {

    private int remainingSeconds = 0;
    private Timeline timeline;
    private FadeTransition fade;

    private Label timeLabel;
    private Label statusLabel;

    @Override
    public void start(Stage stage) {

        TextField minutesField = new TextField();
        minutesField.setPromptText("Enter minutes");

        timeLabel = new Label("00:00");
        timeLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 52));

        statusLabel = new Label();

        Button startButton = new Button("Start");
        Button pauseButton = new Button("Pause / Resume");
        Button resetButton = new Button("Reset");


        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (remainingSeconds > 0) {
                remainingSeconds--;
                updateDisplay();
            }

            if (remainingSeconds == 0) {
                timeline.stop();
                triggerTimeUpAnimation();
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);


        startButton.setOnAction(e -> {
            String input = minutesField.getText().trim();

            try {
                int minutes = Integer.parseInt(input);

                if (minutes <= 0) {
                    throw new NumberFormatException();
                }

                remainingSeconds = minutes * 60;
                updateDisplay();


                if (fade != null) {
                    fade.stop();
                    timeLabel.setOpacity(1.0);
                    timeLabel.setTextFill(Color.BLACK);
                }

                timeline.stop();
                timeline.play();

                statusLabel.setText("");

            } catch (NumberFormatException ex) {
                statusLabel.setTextFill(Color.RED);
                statusLabel.setText("Enter a valid number > 0");
            }
        });


        pauseButton.setOnAction(e -> {
            if (timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
            } else if (timeline.getStatus() == Animation.Status.PAUSED) {
                timeline.play();
            }
        });

        resetButton.setOnAction(e -> {
            timeline.stop();
            remainingSeconds = 0;
            updateDisplay();

            if (fade != null) {
                fade.stop();
            }

            timeLabel.setOpacity(1.0);
            timeLabel.setTextFill(Color.BLACK);
            statusLabel.setText("");
        });

        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                minutesField,
                timeLabel,
                startButton,
                pauseButton,
                resetButton,
                statusLabel
        );

        Scene scene = new Scene(root, 340, 260);
        stage.setTitle("Countdown Timer");
        stage.setScene(scene);
        stage.show();
    }

    private void updateDisplay() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        timeLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void triggerTimeUpAnimation() {
        timeLabel.setTextFill(Color.RED);

        fade = new FadeTransition(Duration.seconds(0.5), timeLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.1);
        fade.setAutoReverse(true);
        fade.setCycleCount(Animation.INDEFINITE);
        fade.play();
    }

    public static void main(String[] args) {
        launch();
    }
}