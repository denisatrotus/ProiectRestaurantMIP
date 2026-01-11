package org.example;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ManagerView {
    private final RestaurantApp app;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    private TableView<Product> menuTable;
    private TextField nameField, priceField, categoryField, detailsField;
    private ComboBox<String> typeCombo;
    private Product selectedProduct = null;

    public ManagerView(RestaurantApp app) {
        this.app = app;
        this.userRepository = new UserRepository();
        this.productRepository = new ProductRepository();
        this.orderRepository = new OrderRepository();
    }

    public Parent getView() {
        BorderPane root = new BorderPane();

        // Top Bar cu Logout
        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #2c3e50;");

        Label adminLabel = new Label("ADMIN PANEL");
        adminLabel.setTextFill(Color.WHITE);
        adminLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        btnLogout.setOnAction(e -> app.showLogin());

        topBar.getChildren().addAll(adminLabel, spacer, btnLogout);
        root.setTop(topBar);

        // Tabs
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-tab-min-height: 40px; -fx-font-size: 14px;");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getTabs().addAll(
                new Tab("👥 Personal", createStaffPane()),
                new Tab("🍔 Meniu", createMenuPane()),
                new Tab("🏷 Oferte", createOffersPane()),
                new Tab("📜 Istoric Global", createHistoryPane())
        );
        root.setCenter(tabPane);

        return root;
    }

    // TAB 1 - PERSONAL
    private VBox createStaffPane() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        TableView<User> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<User, String> uCol = new TableColumn<>("Username"); uCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getUsername()));
        TableColumn<User, String> rCol = new TableColumn<>("Rol"); rCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getRole().toString()));
        table.getColumns().addAll(uCol, rCol);

        Runnable refresh = () -> table.setItems(FXCollections.observableArrayList(userRepository.findAllWaiters()));
        refresh.run();

        HBox controls = new HBox(10);
        TextField userF = new TextField(); userF.setPromptText("User nou");
        PasswordField passF = new PasswordField(); passF.setPromptText("Parola");
        Button btnAdd = new Button("➕ Angajeaza");
        btnAdd.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        btnAdd.setOnAction(e -> {
            if(!userF.getText().isEmpty()) {
                userRepository.save(new User(userF.getText(), passF.getText(), UserRole.WAITER));
                userF.clear(); passF.clear(); refresh.run();
            }
        });

        Button btnDel = new Button("🗑 Concediaza");
        btnDel.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white;");
        btnDel.setOnAction(e -> {
            User s = table.getSelectionModel().getSelectedItem();
            if(s!=null) {
                Alert a = new Alert(Alert.AlertType.CONFIRMATION); a.setContentText("Sigur stergi?");
                if(a.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK) {
                    userRepository.deleteUser(s); refresh.run();
                }
            }
        });

        controls.getChildren().addAll(userF, passF, btnAdd, btnDel);
        layout.getChildren().addAll(new Label("Gestiune Ospatari"), table, controls);
        return layout;
    }

    //  TAB 2 - MENIU
    private BorderPane createMenuPane() {
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(10));

        // Toolbar Import/Export
        HBox tools = new HBox(10);
        tools.setPadding(new Insets(0,0,10,0));
        Button btnImp = new Button("Import JSON"); btnImp.setOnAction(e->handleImport());
        Button btnExp = new Button("Export JSON"); btnExp.setOnAction(e->handleExport());
        tools.getChildren().addAll(btnImp, btnExp);
        layout.setTop(tools);

        // Table
        menuTable = new TableView<>();
        menuTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Product,String> nCol = new TableColumn<>("Nume"); nCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getName()));
        TableColumn<Product,String> cCol = new TableColumn<>("Categorie"); cCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getCategory()));
        TableColumn<Product,String> pCol = new TableColumn<>("Preț"); pCol.setCellValueFactory(c->new SimpleStringProperty(String.valueOf(c.getValue().getPrice())));
        menuTable.getColumns().addAll(nCol, cCol, pCol);
        refreshMenuTable();
        menuTable.getSelectionModel().selectedItemProperty().addListener((o,ov,nv)->{if(nv!=null) populateForm(nv);});
        layout.setCenter(menuTable);

        // Editor Form
        VBox form = new VBox(10);
        form.setPadding(new Insets(10)); form.setPrefWidth(280);
        form.setStyle("-fx-background-color: #f9f9f9; -fx-border-color: #ddd;");

        Label lTitle = new Label("Editor Produs"); lTitle.setFont(Font.font(16));
        typeCombo = new ComboBox<>(); typeCombo.getItems().addAll("FOOD", "DRINK"); typeCombo.setValue("FOOD");
        nameField = new TextField(); nameField.setPromptText("Nume");
        categoryField = new TextField(); categoryField.setPromptText("Categorie");
        priceField = new TextField(); priceField.setPromptText("Pret");
        detailsField = new TextField(); detailsField.setPromptText("Gramaj/Volum");

        Button btnSave = new Button("Salveaza"); btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white;");
        btnSave.setOnAction(e->saveProduct());

        Button btnDel = new Button("Sterge"); btnDel.setMaxWidth(Double.MAX_VALUE);
        btnDel.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white;");
        btnDel.setOnAction(e -> {
            if(selectedProduct!=null){ productRepository.delete(selectedProduct); refreshMenuTable(); clearForm(); }
        });

        Button btnNew = new Button("Formular Nou"); btnNew.setMaxWidth(Double.MAX_VALUE);
        btnNew.setOnAction(e->clearForm());

        form.getChildren().addAll(lTitle, new Label("Tip"), typeCombo, new Label("Detalii"), nameField, categoryField, priceField, detailsField, new Separator(), btnSave, btnDel, btnNew);
        layout.setRight(form);
        return layout;
    }

    //  Helpers Menu
    private void refreshMenuTable() { menuTable.setItems(FXCollections.observableArrayList(productRepository.findAll())); }
    private void populateForm(Product p) {
        selectedProduct=p; nameField.setText(p.getName()); categoryField.setText(p.getCategory()); priceField.setText(String.valueOf(p.getPrice()));
        if(p instanceof Food) { typeCombo.setValue("FOOD"); detailsField.setText(String.valueOf(((Food)p).getWeight())); }
        else { typeCombo.setValue("DRINK"); detailsField.setText(String.valueOf(((Drink)p).getVolume())); }
    }
    private void clearForm() { selectedProduct=null; nameField.clear(); categoryField.clear(); priceField.clear(); detailsField.clear(); menuTable.getSelectionModel().clearSelection(); }

    // Logica Import/Export/Save
    private void saveProduct() {
        try {
            if (nameField.getText().trim().isEmpty() ||
                    categoryField.getText().trim().isEmpty() ||
                    priceField.getText().trim().isEmpty() ||
                    detailsField.getText().trim().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Completeaza toate campurile!").show();
                return;
            }

            String n = nameField.getText().trim();
            String c = categoryField.getText().trim();
            float p = Float.parseFloat(priceField.getText().replace(",", ".").trim());
            float d = Float.parseFloat(detailsField.getText().replace(",", ".").trim());

            if (p < 0 || d < 0) {
                new Alert(Alert.AlertType.WARNING, "Pretul nu poate fi negativ!").show();
                return;
            }

            Product prod;
            if (typeCombo.getValue().equals("FOOD")) {
                prod = new Food(c, n, p, d, false);
            } else {
                prod = new Drink(c, n, p, d);
            }

            if (selectedProduct != null) {
                prod.setId(selectedProduct.getId());

                if (selectedProduct instanceof Food && prod instanceof Food) {
                    ((Food) prod).setVegetarian(((Food) selectedProduct).isVegetarian());
                }
            }

            productRepository.save(prod);

            refreshMenuTable();
            clearForm();

            new Alert(Alert.AlertType.INFORMATION, "Produs actualizat cu succes!").show();

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Pret sau gramaj invalid!").show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Eroare la salvare: " + e.getMessage()).show();
        }
    }

    private void handleExport() {
        try {
            File d = new File("exports"); if(!d.exists()) d.mkdirs();
            String f = "exports/menu_" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".json";
            org.example.Menu m = new org.example.Menu(); productRepository.findAll().forEach(m::addProduct);
            Main.exportMenuToJson(m, f); new Alert(Alert.AlertType.INFORMATION, "Salvat: " + f).show();
        } catch(Exception e) { e.printStackTrace(); }
    }
    private void handleImport() {
        FileChooser fc = new FileChooser(); File f = fc.showOpenDialog(null);
        if(f!=null) {
            try {
                List<Product> l = new com.fasterxml.jackson.databind.ObjectMapper().readValue(f, new com.fasterxml.jackson.core.type.TypeReference<List<Product>>(){});
                productRepository.replaceMenu(l); refreshMenuTable();
            } catch(Exception e) { new Alert(Alert.AlertType.ERROR, e.getMessage()).show(); }
        }
    }

    //  TAB 3 - OFERTE
    private ScrollPane createOffersPane() {

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");

        VBox container = new VBox(30);
        container.setPadding(new Insets(40));
        container.setAlignment(Pos.TOP_CENTER);

        Label mainTitle = new Label("Oferte");
        mainTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        mainTitle.setTextFill(Color.web("#2c3e50"));

        Label subTitle = new Label("Activeaza sau dezactiveaza promotiile in timp real. Modificarile se aplica instantaneu pentru toti ospatarii.");
        subTitle.setFont(Font.font("Segoe UI", 16));
        subTitle.setTextFill(Color.web("#7f8c8d"));

        FlowPane cardsContainer = new FlowPane();
        cardsContainer.setHgap(30);
        cardsContainer.setVgap(30);
        cardsContainer.setAlignment(Pos.CENTER);

        //  1. CARD HAPPY HOUR
        VBox cardHappy = createOfferCard(
                "Happy Hour",
                "A doua bautura are reducere 50%",
                "🍹",
                OfferService.happyHourActive,
                (isActive) -> OfferService.happyHourActive = isActive
        );

        //  2. CARD MEAL DEAL
        VBox cardMeal = createOfferCard(
                "Meal Deal",
                "Pizza + Desert -> Desert redus 25%",
                "🍰",
                OfferService.mealDealActive,
                (isActive) -> OfferService.mealDealActive = isActive
        );

        //  3. CARD PARTY PACK
        VBox cardParty = createOfferCard(
                "Party Pack",
                "La 4 Pizza -> 1 este GRATIS",
                "🍕",
                OfferService.partyPackActive,
                (isActive) -> OfferService.partyPackActive = isActive
        );

        cardsContainer.getChildren().addAll(cardHappy, cardMeal, cardParty);

        container.getChildren().addAll(mainTitle, subTitle, cardsContainer);
        scroll.setContent(container);

        return scroll;
    }

    //  HELPER: Generator de Carduri Oferta
    private VBox createOfferCard(String title, String desc, String icon, boolean isInitiallyActive, java.util.function.Consumer<Boolean> onToggle) {
        VBox card = new VBox(15);
        card.setPrefSize(300, 250);
        card.setPadding(new Insets(25));
        card.setAlignment(Pos.TOP_LEFT);

        // Stiluri CSS inline pentru starea Active vs Inactive
        String styleActive = "-fx-background-color: #e8f8f5; -fx-background-radius: 15; -fx-border-color: #2ecc71; -fx-border-radius: 15; -fx-border-width: 2; -fx-effect: dropshadow(three-pass-box, rgba(46, 204, 113, 0.2), 10, 0, 0, 5);";
        String styleInactive = "-fx-background-color: white; -fx-background-radius: 15; -fx-border-color: #ecf0f1; -fx-border-radius: 15; -fx-border-width: 2; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 5);";

        // Iconita
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 48px;");

        // Titlu
        Label titleLbl = new Label(title);
        titleLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        titleLbl.setTextFill(Color.web("#2c3e50"));

        // Descriere
        Label descLbl = new Label(desc);
        descLbl.setWrapText(true);
        descLbl.setFont(Font.font("Segoe UI", 14));
        descLbl.setTextFill(Color.web("#7f8c8d"));
        descLbl.setPrefHeight(60); // Spatiu fix pt text

        // Toggle Switch (facut dintr-un ToggleButton)
        ToggleButton toggle = new ToggleButton(isInitiallyActive ? "ACTIV" : "INACTIV");
        toggle.setSelected(isInitiallyActive);
        toggle.setPrefWidth(120);

        // Stil initial
        card.setStyle(isInitiallyActive ? styleActive : styleInactive);
        styleToggle(toggle, isInitiallyActive);

        // Logica la Click
        toggle.setOnAction(e -> {
            boolean active = toggle.isSelected();
            toggle.setText(active ? "ACTIV" : "INACTIV");
            card.setStyle(active ? styleActive : styleInactive); // Schimba culoarea cardului
            styleToggle(toggle, active); // Schimba culoarea butonului
            onToggle.accept(active); // Actualizeaza OfferService
        });

        // Spacer ca sa impinga butonul jos
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(iconLbl, titleLbl, descLbl, spacer, toggle);
        return card;
    }

    private void styleToggle(ToggleButton btn, boolean active) {
        if (active) {
            btn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-cursor: hand;");
        } else {
            btn.setStyle("-fx-background-color: #bdc3c7; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-cursor: hand;");
        }
    }

    //  TAB 4: ISTORIC
    private StackPane createHistoryPane() {
        StackPane root = new StackPane(); root.setPadding(new Insets(10));
        TableView<RestaurantOrder> t = new TableView<>();

        TableColumn<RestaurantOrder,String> c1 = new TableColumn<>("ID"); c1.setCellValueFactory(c->new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        TableColumn<RestaurantOrder,String> c2 = new TableColumn<>("Masa"); c2.setCellValueFactory(c->new SimpleStringProperty(String.valueOf(c.getValue().getTableNumber())));
        TableColumn<RestaurantOrder,String> c3 = new TableColumn<>("Ospatar"); c3.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getUser().getUsername()));
        TableColumn<RestaurantOrder,String> c4 = new TableColumn<>("Produse"); c4.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getProductsSummary())); c4.setPrefWidth(400);
        TableColumn<RestaurantOrder,String> c5 = new TableColumn<>("Total"); c5.setCellValueFactory(c->new SimpleStringProperty(String.format("%.2f", c.getValue().getFinalTotal())));

        t.getColumns().addAll(c1, c2, c3, c4, c5);

        ProgressIndicator spin = new ProgressIndicator(); spin.setMaxSize(50,50); spin.setVisible(false);
        Button btn = new Button("Reincarca");
        btn.setOnAction(e->loadHistory(t, spin));

        VBox vbox = new VBox(10, btn, t);
        root.getChildren().addAll(vbox, spin);
        loadHistory(t, spin); // Auto load
        return root;
    }

    private void loadHistory(TableView<RestaurantOrder> t, ProgressIndicator spin) {
        Task<List<RestaurantOrder>> task = new Task<>(){ @Override protected List<RestaurantOrder> call() throws Exception { return orderRepository.findAll(); }};
        spin.visibleProperty().bind(task.runningProperty());
        t.disableProperty().bind(task.runningProperty());
        task.setOnSucceeded(e->t.setItems(FXCollections.observableArrayList(task.getValue())));
        Executors.newSingleThreadExecutor().submit(task);
    }
}