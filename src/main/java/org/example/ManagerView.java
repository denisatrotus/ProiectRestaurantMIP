package org.example;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.Optional;

public class ManagerView {
    private final RestaurantApp app;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    // --- ELEMENTE UI PENTRU MENIU (Global pentru a le accesa in listeneri) ---
    private TableView<Product> menuTable;
    private TextField nameField, priceField, categoryField, detailsField;
    private ComboBox<String> typeCombo;
    private Product selectedProduct = null; // Produsul selectat curent (pentru editare)

    public ManagerView(RestaurantApp app) {
        this.app = app;
        this.userRepository = new UserRepository();
        this.productRepository = new ProductRepository();
        this.orderRepository = new OrderRepository();
    }

    public Parent getView() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab staffTab = new Tab("Personal", createStaffPane());
        Tab menuTab = new Tab("Meniu", createMenuPane());
        Tab offersTab = new Tab("Oferte", createOffersPane());
        Tab historyTab = new Tab("Istoric Global", createHistoryPane());

        tabPane.getTabs().addAll(staffTab, menuTab, offersTab, historyTab);

        Button btnLogout = new Button("Logout");
        btnLogout.setOnAction(e -> app.showLogin());

        BorderPane root = new BorderPane();
        root.setTop(new ToolBar(btnLogout));
        root.setCenter(tabPane);

        return root;
    }

    // --- TAB 1: PERSONAL ---
    private VBox createStaffPane() {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(10));

        TableView<User> table = new TableView<>();
        TableColumn<User, String> userCol = new TableColumn<>("Username");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));

        TableColumn<User, String> roleCol = new TableColumn<>("Rol");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().toString()));

        table.getColumns().addAll(userCol, roleCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Runnable refresh = () -> table.setItems(FXCollections.observableArrayList(userRepository.findAllWaiters()));
        refresh.run();

        TextField userF = new TextField(); userF.setPromptText("User nou");
        PasswordField passF = new PasswordField(); passF.setPromptText("Parola");
        Button btnAdd = new Button("Angajează Ospătar");
        btnAdd.setOnAction(e -> {
            if (!userF.getText().isEmpty()) {
                userRepository.save(new User(userF.getText(), passF.getText(), UserRole.WAITER));
                userF.clear(); passF.clear();
                refresh.run();
            }
        });

        Button btnDel = new Button("Concediază (Șterge)");
        btnDel.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
        btnDel.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Confirmare critică");
                alert.setHeaderText("Șterge ospătarul " + selected.getUsername() + "?");
                alert.setContentText("ATENȚIE: Se va șterge și întreg istoricul comenzilor sale!");

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    userRepository.deleteUser(selected);
                    refresh.run();
                }
            }
        });

        HBox controls = new HBox(10, userF, passF, btnAdd, btnDel);
        layout.getChildren().addAll(new Label("Gestiune Ospătari"), table, controls);
        return layout;
    }

    // --- TAB 2: MENIU (COMPLET) ---
    private BorderPane createMenuPane() {
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(10));

        // 1. TOOLBAR SUS (Import/Export)
        Button btnImport = new Button("Import JSON");
        Button btnExport = new Button("Export JSON");

        btnExport.setOnAction(e -> handleExport());
        btnImport.setOnAction(e -> handleImport());

        ToolBar menuBar = new ToolBar(btnImport, btnExport);
        layout.setTop(menuBar);

        // 2. TABEL PRODUSE (Centru)
        menuTable = new TableView<>();

        TableColumn<Product, String> nameCol = new TableColumn<>("Nume");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Product, String> catCol = new TableColumn<>("Categorie");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));

        TableColumn<Product, String> priceCol = new TableColumn<>("Preț");
        priceCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getPrice())));

        menuTable.getColumns().addAll(nameCol, catCol, priceCol);
        menuTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        refreshMenuTable(); // Populare initiala

        // Listener Selectie: Când dai click pe tabel, se populează formularul
        menuTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateForm(newVal);
            }
        });

        layout.setCenter(menuTable);

        // 3. FORMULAR EDITARE/ADAUGARE (Dreapta)
        VBox formPanel = new VBox(10);
        formPanel.setPadding(new Insets(10));
        formPanel.setPrefWidth(300);
        formPanel.setStyle("-fx-border-color: #ccc; -fx-border-width: 0 0 0 1;");

        Label formTitle = new Label("Editor Produs");
        formTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        nameField = new TextField(); nameField.setPromptText("Nume");
        categoryField = new TextField(); categoryField.setPromptText("Categorie");
        priceField = new TextField(); priceField.setPromptText("Preț");
        detailsField = new TextField(); detailsField.setPromptText("Gramaj/Volum");

        typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("FOOD", "DRINK");
        typeCombo.setValue("FOOD");

        // Butoane Formular
        Button btnSave = new Button("Salvează Produs");
        btnSave.setStyle("-fx-background-color: #28a745; -fx-text-fill: white;");
        btnSave.setMaxWidth(Double.MAX_VALUE);

        Button btnDelete = new Button("Șterge Selectat");
        btnDelete.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
        btnDelete.setMaxWidth(Double.MAX_VALUE);

        Button btnClear = new Button("Curăță Formular (Produs Nou)");
        btnClear.setMaxWidth(Double.MAX_VALUE);

        // Actiuni Butoane Formular
        btnSave.setOnAction(e -> saveProduct());

        btnDelete.setOnAction(e -> {
            if (selectedProduct != null) {
                productRepository.delete(selectedProduct);
                refreshMenuTable();
                clearForm();
            } else {
                new Alert(Alert.AlertType.WARNING, "Selectează un produs pentru a-l șterge!").show();
            }
        });

        btnClear.setOnAction(e -> clearForm());

        // Layout Formular
        GridPane grid = new GridPane();
        grid.setVgap(10); grid.setHgap(10);
        grid.addRow(0, new Label("Tip:"), typeCombo);
        grid.addRow(1, new Label("Nume:"), nameField);
        grid.addRow(2, new Label("Categorie:"), categoryField);
        grid.addRow(3, new Label("Preț:"), priceField);
        grid.addRow(4, new Label("Detalii:"), detailsField);

        formPanel.getChildren().addAll(formTitle, grid, btnSave, btnDelete, btnClear);

        layout.setRight(formPanel);

        return layout;
    }

    // --- LOGICĂ MENIU (Helpers) ---

    private void refreshMenuTable() {
        menuTable.setItems(FXCollections.observableArrayList(productRepository.findAll()));
    }

    private void populateForm(Product p) {
        selectedProduct = p;
        nameField.setText(p.getName());
        categoryField.setText(p.getCategory());
        priceField.setText(String.valueOf(p.getPrice()));

        if (p instanceof Food) {
            typeCombo.setValue("FOOD");
            detailsField.setText(String.valueOf(((Food) p).getWeight()));
        } else if (p instanceof Drink) {
            typeCombo.setValue("DRINK");
            detailsField.setText(String.valueOf(((Drink) p).getVolume()));
        }
    }

    private void clearForm() {
        selectedProduct = null;
        nameField.clear();
        categoryField.clear();
        priceField.clear();
        detailsField.clear();
        menuTable.getSelectionModel().clearSelection();
    }

    private void saveProduct() {
        try {
            String name = nameField.getText();
            String cat = categoryField.getText();
            // Validare simplă ca să nu crape la parse
            if (priceField.getText().isEmpty() || detailsField.getText().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Completează toate câmpurile!").show();
                return;
            }

            float price = Float.parseFloat(priceField.getText());
            float details = Float.parseFloat(detailsField.getText());
            String type = typeCombo.getValue();

            Product p;
            // Creăm obiectul nou
            if (type.equals("FOOD")) {
                p = new Food(cat, name, price, details, false);
            } else {
                p = new Drink(cat, name, price, details);
            }

            // --- LOGICA DE UPDATE ---
            if (selectedProduct != null) {
                // Pasul A: Ștergem produsul vechi din baza de date
                productRepository.delete(selectedProduct);
            }

            // Pasul B: Salvăm produsul nou (care va primi un ID nou automat)
            productRepository.save(p);

            // Pasul C: Refresh la UI și Formular
            refreshMenuTable();
            clearForm();

            new Alert(Alert.AlertType.INFORMATION, "Produs salvat/actualizat!").show();

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Preț sau Detalii invalide (trebuie numere)!").show();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Eroare la salvare: " + e.getMessage()).show();
        }
    }

    private void handleExport() {
        try {
            // 1. Ne asigurăm că există folderul "exports"
            File directory = new File("exports");
            if (!directory.exists()) {
                directory.mkdirs(); // Crează folderul dacă nu există
            }

            // 2. Generăm un nume unic folosind data și ora (ex: menu_export_2024-01-10_17-30.json)
            String timestamp = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));

            // Calea completă a fișierului
            String filename = "exports/menu_export_" + timestamp + ".json";

            // 3. Pregătim datele
            org.example.Menu m = new org.example.Menu();
            productRepository.findAll().forEach(m::addProduct);

            // 4. Apelăm funcția de scriere din Main
            Main.exportMenuToJson(m, filename);

            // 5. Mesaj de confirmare
            new Alert(Alert.AlertType.INFORMATION, "Export realizat automat în:\n" + filename).show();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Eroare la export: " + e.getMessage()).show();
            e.printStackTrace();
        }
    }

    private void handleImport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Meniu JSON (Înlocuire Totală)");
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            try {
                // 1. Citim lista din JSON
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                List<Product> products = mapper.readValue(file,
                        new com.fasterxml.jackson.core.type.TypeReference<List<Product>>(){});

                // 2. Apelăm metoda care ȘTERGE tot și pune lista nouă
                productRepository.replaceMenu(products);

                // 3. Reîmprospătăm tabelul din interfață
                refreshMenuTable();

                new Alert(Alert.AlertType.INFORMATION, "Import realizat cu succes!\nMeniul a fost înlocuit complet.").show();

            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Eroare import: " + e.getMessage()).show();
            }
        }
    }


    // --- TAB 3: OFERTE ---
    private VBox createOffersPane() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));

        CheckBox chkHappy = new CheckBox("Happy Hour (A doua băutură -50%)");
        chkHappy.setSelected(OfferService.happyHourActive);
        chkHappy.setOnAction(e -> OfferService.happyHourActive = chkHappy.isSelected());

        CheckBox chkMeal = new CheckBox("Meal Deal (Pizza + Desert -> Desert -25%)");
        chkMeal.setSelected(OfferService.mealDealActive);
        chkMeal.setOnAction(e -> OfferService.mealDealActive = chkMeal.isSelected());

        CheckBox chkParty = new CheckBox("Party Pack (4 Pizza -> 1 Gratis)");
        chkParty.setSelected(OfferService.partyPackActive);
        chkParty.setOnAction(e -> OfferService.partyPackActive = chkParty.isSelected());

        layout.getChildren().addAll(new Label("Control Oferte Active"), chkHappy, chkMeal, chkParty);
        return layout;
    }

    // --- TAB 4: ISTORIC ---
    private VBox createHistoryPane() {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(10));

        TableView<RestaurantOrder> table = new TableView<>();

        // Col 1: ID
        TableColumn<RestaurantOrder, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        idCol.setPrefWidth(50);

        // Col 2: Masa
        TableColumn<RestaurantOrder, String> tableCol = new TableColumn<>("Masa");
        tableCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTableNumber())));

        // Col 3: Ospatar
        TableColumn<RestaurantOrder, String> waiterCol = new TableColumn<>("Ospătar");
        waiterCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUser().getUsername()));

        // Col 4: PRODUSE (Aici apare lista detaliată)
        TableColumn<RestaurantOrder, String> productsCol = new TableColumn<>("Produse Comandate");
        productsCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductsSummary()));
        productsCol.setPrefWidth(400); // Lățime generoasă

        // Col 5: Total
        TableColumn<RestaurantOrder, String> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f RON", c.getValue().getFinalTotal())));

        table.getColumns().addAll(idCol, tableCol, waiterCol, productsCol, totalCol);
        table.setItems(FXCollections.observableArrayList(orderRepository.findAll()));

        Button btnRefresh = new Button("Reîncarcă Istoric");
        btnRefresh.setOnAction(e -> table.setItems(FXCollections.observableArrayList(orderRepository.findAll())));

        layout.getChildren().addAll(btnRefresh, table);
        return layout;
    }
}