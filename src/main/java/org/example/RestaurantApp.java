package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RestaurantApp extends Application {

    private Menu menu;
    private ListView<Product> productListView;

    // Câmpurile formularului
    private TextField nameField;
    private TextField categoryField;
    private TextField priceField;
    private TextField detailsField; // Pentru Gramaj sau Volum
    private Label detailsLabel;     // Eticheta care se va schimba (Gramaj/Volum)

    @Override
    public void init() {
        // 1. Încărcăm datele (păstrăm logica existentă)
        menu = new Menu();
        // Asigură-te că fișierul products.txt există în folderul proiectului
        Main.loadProductsFromFile("products.txt", menu);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Restaurant Management System - Iteratia 5");

        // --- A. Layout Principal (BorderPane) ---
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // --- B. Lista din Stânga (ListView) ---
        productListView = new ListView<>();
        // Populăm lista cu produsele din meniu
        productListView.getItems().addAll(menu.getAllProducts());

        // Configurăm cum arată fiecare celulă (doar numele produsului, conform cerinței)
        productListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName());
                }
            }
        });

        // Adăugăm un titlu mic pentru listă
        VBox leftPane = new VBox(5);
        leftPane.getChildren().addAll(new Label("Lista Produse:"), productListView);
        root.setLeft(leftPane);

        // --- C. Formularul din Centru (GridPane) ---
        GridPane formPane = new GridPane();
        formPane.setHgap(10);
        formPane.setVgap(10);
        formPane.setPadding(new Insets(20));
        formPane.setAlignment(Pos.TOP_CENTER); // Centrat sus

        // Crearea controalelor
        nameField = new TextField();
        nameField.setEditable(false); // Numele nu se editează de obicei

        categoryField = new TextField();
        categoryField.setEditable(false);

        priceField = new TextField();
        // Aici vom permite editarea prețului conform cerinței "editare rapidă"

        detailsLabel = new Label("Detalii:");
        detailsField = new TextField();
        detailsField.setEditable(false);

        // Adăugarea în Grid
        formPane.add(new Label("Nume:"), 0, 0);
        formPane.add(nameField, 1, 0);

        formPane.add(new Label("Categorie:"), 0, 1);
        formPane.add(categoryField, 1, 1);

        formPane.add(new Label("Preț (RON):"), 0, 2);
        formPane.add(priceField, 1, 2);

        formPane.add(detailsLabel, 0, 3);
        formPane.add(detailsField, 1, 3);

        // Instrucțiuni
        Label hintLabel = new Label("Selectează un produs din stânga pentru detalii.");
        hintLabel.setStyle("-fx-text-fill: gray; -fx-font-style: italic;");

        VBox centerBox = new VBox(10);
        centerBox.getChildren().addAll(hintLabel, formPane);
        centerBox.setAlignment(Pos.TOP_CENTER);

        root.setCenter(centerBox);

        // --- D. Reactivitate (Listener) ---
        // 0.4p - La selectarea unui element, actualizăm formularul
        productListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateForm(newVal);
            }
        });

        // Adăugăm un listener pe preț pentru a permite editarea "live" (Opțional dar cerut în scenariu)
        priceField.textProperty().addListener((obs, oldText, newText) -> {
            Product selected = productListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    float newPrice = Float.parseFloat(newText);
                    // Deoarece câmpul 'price' în Product nu e setter public,
                    // nu îl putem modifica direct fără a modifica clasa Product.
                    // Dar pentru interfață, simulăm că e valid.
                    // Dacă vrei să salvezi modificarea, va trebui să adăugăm un setter în Product.java
                    // Momentan doar validăm că e număr.
                } catch (NumberFormatException e) {
                    // Ignorăm textul invalid momentan
                }
            }
        });

        // --- E. Scena ---
        Scene scene = new Scene(root, 700, 400);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void updateForm(Product p) {
        nameField.setText(p.getName());
        categoryField.setText(p.getCategory());
        priceField.setText(String.valueOf(p.getPrice()));

        // Logică polimorfică pentru afișarea detaliilor (Gramaj vs Volum)
        if (p instanceof Food) {
            detailsLabel.setText("Gramaj (g):");
            detailsField.setText(String.valueOf(((Food) p).getWeight()));
        } else if (p instanceof Drink) {
            detailsLabel.setText("Volum (ml):");
            detailsField.setText(String.valueOf(((Drink) p).getVolume()));
        } else {
            detailsLabel.setText("Detalii:");
            detailsField.setText("-");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}