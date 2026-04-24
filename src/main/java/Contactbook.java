package org.example;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Contactbook extends Application {

    private Stage stage;
    private static final String FILE_NAME = "contacts.txt";

    private ListView<String> contactListView;
    private Label listErrorLabel;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        Scene scene1 = createListScene();
        stage.setTitle("Contact Book");
        stage.setScene(scene1);
        stage.show();

        loadContacts(); // initial load
    }


    private Scene createListScene() {

        contactListView = new ListView<>();
        listErrorLabel = new Label();

        Button addButton = new Button("Add New");
        Button deleteButton = new Button("Delete Selected");
        Button refreshButton = new Button("Refresh");

        addButton.setOnAction(e -> stage.setScene(createAddScene()));

        deleteButton.setOnAction(e -> deleteSelectedContact());

        refreshButton.setOnAction(e -> loadContacts());

        VBox layout = new VBox(12);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                contactListView,
                addButton,
                deleteButton,
                refreshButton,
                listErrorLabel
        );

        return new Scene(layout, 480, 380);
    }


    private Scene createAddScene() {

        TextField nameField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();
        Label errorLabel = new Label();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);

        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);

        Button saveButton = new Button("Save");
        Button cancelButton = new Button("Cancel");

        saveButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                errorLabel.setText("All fields are required!");
                return;
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
                writer.write(name + "|" + phone + "|" + email);
                writer.newLine();

                loadContacts();
                stage.setScene(createListScene());

            } catch (IOException ex) {
                errorLabel.setText("Error saving contact!");
            }
        });

        cancelButton.setOnAction(e -> stage.setScene(createListScene()));

        VBox layout = new VBox(12);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                grid,
                saveButton,
                cancelButton,
                errorLabel
        );

        return new Scene(layout, 480, 380);
    }


    private void loadContacts() {
        contactListView.getItems().clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");

                if (parts.length == 3) {
                    String display = parts[0] + " --- " + parts[1] + "@" + parts[2];
                    contactListView.getItems().add(display);
                }
            }

            listErrorLabel.setText("");

        } catch (FileNotFoundException ex) {

            listErrorLabel.setText("No contacts yet.");
        } catch (IOException ex) {
            listErrorLabel.setText("Error loading contacts!");
        }
    }


    private void deleteSelectedContact() {
        String selected = contactListView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            listErrorLabel.setText("No contact selected!");
            return;
        }

        List<String> remaining = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");

                if (parts.length == 3) {
                    String display = parts[0] + " --- " + parts[1] + "@" + parts[2];

                    if (!display.equals(selected)) {
                        remaining.add(line);
                    }
                }
            }
        } catch (IOException ex) {
            listErrorLabel.setText("Error reading file!");
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (String line : remaining) {
                writer.write(line);
                writer.newLine();
            }

            loadContacts();

        } catch (IOException ex) {
            listErrorLabel.setText("Error updating file!");
        }
    }

    public static void main(String[] args) {
        launch();
    }
}