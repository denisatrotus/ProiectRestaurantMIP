package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class RestaurantApp extends Application {

    private ProductRepository repository;
    private ListView<Product> productListView;

    // Form fields
    private TextField nameField, categoryField, priceField, detailsField;
    private Label detailsLabel;

    // NOTA: Nu mai folosim init() pentru conectare, ca sa putem afisa erori vizuale in start()

    @Override
    public void stop() {
        // Închidem conexiunea când se oprește aplicația
        if (repository != null) {
            repository.close();
        }
    }

    @Override
    public void start(Stage primaryStage) {
        // --- 1. CONECTARE BAZA DE DATE (Critic) ---
        try {
            repository = new ProductRepository();
        } catch (Exception e) {
            e.printStackTrace(); // Printeaza eroarea si in consola pentru detalii tehnice

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Eroare Fatala Conexiune");
            alert.setHeaderText("Nu m-am putut conecta la PostgreSQL!");
            alert.setContentText("Cauza posibila: " + e.getMessage() + "\n\n");
            alert.showAndWait();

            // Oprim aplicatia daca nu avem baza de date
            return;
        }

        primaryStage.setTitle("Restaurant Management System - SQL Edition");

        BorderPane root = new BorderPane();

        // --- 2. MENUBAR ---
        MenuBar menuBar = new MenuBar();

        // Folosim explicit pachetul JavaFX pentru a evita conflictul cu clasa ta Menu
        javafx.scene.control.Menu fileMenu = new javafx.scene.control.Menu("File");

        MenuItem importItem = new MenuItem("Import JSON");
        importItem.setOnAction(e -> handleImport(primaryStage));

        MenuItem exportItem = new MenuItem("Export JSON");
        exportItem.setOnAction(e -> handleExport(primaryStage));

        fileMenu.getItems().addAll(importItem, exportItem);
        menuBar.getMenus().add(fileMenu);

        root.setTop(menuBar);

        // --- 3. LISTA (Stanga) ---
        productListView = new ListView<>();
        refreshListFromDB(); // Incarcam datele imediat dupa conectare

        productListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getName());
            }
        });

        VBox leftPane = new VBox(5);
        leftPane.setPadding(new Insets(10));
        leftPane.getChildren().addAll(new Label("Produse (DB):"), productListView);
        root.setLeft(leftPane);

        // --- 4. FORMULAR (Centru) ---
        GridPane formPane = new GridPane();
        formPane.setHgap(10);
        formPane.setVgap(10);
        formPane.setPadding(new Insets(20));
        formPane.setAlignment(Pos.TOP_CENTER);

        nameField = new TextField(); nameField.setEditable(false);
        categoryField = new TextField(); categoryField.setEditable(false);
        priceField = new TextField();
        detailsField = new TextField(); detailsField.setEditable(false);
        detailsLabel = new Label("Detalii:");

        formPane.add(new Label("Nume:"), 0, 0); formPane.add(nameField, 1, 0);
        formPane.add(new Label("Categorie:"), 0, 1); formPane.add(categoryField, 1, 1);
        formPane.add(new Label("Pret (RON):"), 0, 2); formPane.add(priceField, 1, 2);
        formPane.add(detailsLabel, 0, 3); formPane.add(detailsField, 1, 3);

        VBox centerBox = new VBox(10);
        centerBox.getChildren().addAll(new Label("Detalii Produs"), formPane);
        centerBox.setAlignment(Pos.TOP_CENTER);
        root.setCenter(centerBox);

        // Listener Selectie
        productListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) updateForm(newVal);
        });

        // Editare Pret (Vizual)
        priceField.textProperty().addListener((obs, oldText, newText) -> {
            Product selected = productListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    selected.setPrice(Float.parseFloat(newText));
                } catch (NumberFormatException ignored) {}
            }
        });

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // --- METODE AJUTATOARE ---

    private void refreshListFromDB() {
        if (repository != null) {
            List<Product> products = repository.findAll();
            productListView.getItems().setAll(products);
        }
    }

    private void handleImport(Stage stage) {
        if (repository == null) return;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Meniu JSON (Cu Înlocuire)");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();

                // 1. Citim noile produse din fisier
                List<Product> importedProducts = mapper.readValue(file, new TypeReference<List<Product>>(){});

                // 2. STERGEM TOT CE ERA INAINTE IN BAZA DE DATE (Evitam duplicatele)
                repository.deleteAll();

                // 3. Salvam noile produse
                repository.saveAll(importedProducts);

                // 4. Reimprospatam lista pe ecran
                refreshListFromDB();

                new Alert(Alert.AlertType.INFORMATION, "Meniul a fost actualizat cu succes!\nTotal produse: " + importedProducts.size()).show();

            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Eroare Import: " + e.getMessage()).show();
            }
        }
    }

    private void handleExport(Stage stage) {
        if (repository == null) return;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Meniu JSON");
        fileChooser.setInitialFileName("menu_export_db.json");
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try {
                // Luam datele proaspete din DB
                List<Product> products = repository.findAll();

                // Construim un meniu temporar doar pentru a folosi metoda de export din Main
                org.example.Menu tempMenu = new org.example.Menu();
                products.forEach(tempMenu::addProduct);

                Main.exportMenuToJson(tempMenu, file.getAbsolutePath());

                new Alert(Alert.AlertType.INFORMATION, "Export Reusit!").show();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Eroare Export: " + e.getMessage()).show();
            }
        }
    }

    private void updateForm(Product p) {
        nameField.setText(p.getName());
        categoryField.setText(p.getCategory());
        priceField.setText(String.valueOf(p.getPrice()));

        if (p instanceof Food) {
            detailsLabel.setText("Gramaj (g):");
            detailsField.setText(String.valueOf(((Food) p).getWeight()));
        } else if (p instanceof Drink) {
            detailsLabel.setText("Volum (ml):");
            detailsField.setText(String.valueOf(((Drink) p).getVolume()));
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}