package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.*;

public class ExpenseTracker extends Application {

    private static final String FILE_NAME = "expenses.txt";

    @Override
    public void start(Stage stage) {


        TextField categoryField = new TextField();
        TextField amountField = new TextField();
        TextField noteField = new TextField();


        Label statusLabel = new Label();


        TextArea summaryArea = new TextArea();
        summaryArea.setEditable(false);


        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Category:"), 0, 0);
        grid.add(categoryField, 1, 0);

        grid.add(new Label("Amount:"), 0, 1);
        grid.add(amountField, 1, 1);

        grid.add(new Label("Note:"), 0, 2);
        grid.add(noteField, 1, 2);


        Button addButton = new Button("Add Expense");
        Button showButton = new Button("Show Summary");
        Button clearButton = new Button("Clear Fields");


        addButton.setOnAction(e -> {
            String category = categoryField.getText().trim();
            String amountText = amountField.getText().trim();
            String note = noteField.getText().trim();

            if (category.isEmpty() || amountText.isEmpty()) {
                statusLabel.setTextFill(Color.RED);
                statusLabel.setText("Category and Amount are required!");
                return;
            }

            try {
                double amount = Double.parseDouble(amountText);

                try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
                    writer.write(category + "|" + amount + "|" + note);
                    writer.newLine();
                }

                statusLabel.setTextFill(Color.GREEN);
                statusLabel.setText("Saved!");

            } catch (NumberFormatException ex) {
                statusLabel.setTextFill(Color.RED);
                statusLabel.setText("Invalid amount format!");
            } catch (IOException ex) {
                statusLabel.setTextFill(Color.RED);
                statusLabel.setText("Error saving file!");
            }
        });

        showButton.setOnAction(e -> {
            StringBuilder summary = new StringBuilder();
            double total = 0.0;

            try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
                String line;

                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\\|");

                    if (parts.length >= 2) {
                        String category = parts[0];
                        double amount = Double.parseDouble(parts[1]);
                        String note = parts.length > 2 ? parts[2] : "";

                        total += amount;

                        summary.append(String.format("%s --- $%.2f (%s)%n",
                                category, amount, note));
                    }
                }

                summary.append(String.format("Total: $%.2f", total));
                summaryArea.setText(summary.toString());

            } catch (FileNotFoundException ex) {
                summaryArea.setText("No expenses recorded yet.");
            } catch (IOException | NumberFormatException ex) {
                summaryArea.setText("Error reading file.");
            }
        });


        clearButton.setOnAction(e -> {
            categoryField.clear();
            amountField.clear();
            noteField.clear();
            statusLabel.setText("");
        });

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(
                grid,
                addButton,
                showButton,
                clearButton,
                statusLabel,
                summaryArea
        );

        Scene scene = new Scene(root, 460, 420);
        stage.setTitle("Expense Tracker");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
