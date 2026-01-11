package org.example;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.stream.Collectors;

public class GuestView {
    private final RestaurantApp app;
    private final ProductRepository productRepository;

    private TableView<Product> table;
    private List<Product> allProducts;

    private TextField searchField;
    private ComboBox<String> typeCombo;
    private CheckBox vegCheck;
    private TextField minPriceField, maxPriceField;

    private Label detailName, detailPrice, detailDesc, detailExtra;

    public GuestView(RestaurantApp app, ProductRepository productRepository) {
        this.app = app;
        this.productRepository = productRepository;
        this.allProducts = productRepository.findAll();
    }

    /// DESIGN

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f6f7;");

        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setStyle("-fx-background-color: #2c3e50;");

        Button btnBack = new Button("← Inapoi");
        btnBack.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-border-color: white; -fx-border-radius: 3; -fx-cursor: hand;");
        btnBack.setOnAction(e -> app.showLogin());

        Label title = new Label("Meniul Restaurantului");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(btnBack, spacer, title);
        root.setTop(header);

        HBox filters = new HBox(15);
        filters.setAlignment(Pos.CENTER_LEFT);
        filters.setPadding(new Insets(15));
        filters.setStyle("-fx-background-color: white; -fx-effect: dropshadow(one-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");

        searchField = new TextField();
        searchField.setPromptText("Cauta produs...");
        searchField.setPrefWidth(200);

        typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Toate", "Mancare", "Bautura");
        typeCombo.setValue("Toate");

        vegCheck = new CheckBox("Vegetarian");

        minPriceField = new TextField(); minPriceField.setPromptText("Min"); minPriceField.setPrefWidth(60);
        maxPriceField = new TextField(); maxPriceField.setPromptText("Max"); maxPriceField.setPrefWidth(60);

        Button btnFilter = new Button("Aplica Filtre");
        btnFilter.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-cursor: hand;");
        btnFilter.setOnAction(e -> applyFilters());

        filters.getChildren().addAll(new Label("Cauta:"), searchField, new Separator(javafx.geometry.Orientation.VERTICAL),
                new Label("Tip:"), typeCombo, vegCheck, new Separator(javafx.geometry.Orientation.VERTICAL),
                new Label("Pret:"), minPriceField, new Label("-"), maxPriceField, btnFilter);

        VBox centerBox = new VBox(0);
        centerBox.getChildren().add(filters);

        table = new TableView<>();
        styleTable(table);

        TableColumn<Product, String> nameCol = new TableColumn<>("Produs");
        nameCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getName()));

        TableColumn<Product, String> catCol = new TableColumn<>("Categorie");
        catCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getCategory()));

        TableColumn<Product, String> priceCol = new TableColumn<>("Pret");
        priceCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f RON", cell.getValue().getPrice())));
        priceCol.setStyle("-fx-alignment: CENTER-RIGHT; -fx-font-weight: bold;");

        table.getColumns().addAll(nameCol, catCol, priceCol);
        table.setItems(FXCollections.observableArrayList(allProducts));
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> showDetails(newVal));

        VBox.setVgrow(table, Priority.ALWAYS);
        centerBox.getChildren().add(table);
        root.setCenter(centerBox);

        VBox detailsPane = new VBox(20);
        detailsPane.setPrefWidth(300);
        detailsPane.setPadding(new Insets(30));
        detailsPane.setStyle("-fx-background-color: white; -fx-border-color: #ecf0f1; -fx-border-width: 0 0 0 1;");
        detailsPane.setAlignment(Pos.TOP_CENTER);

        Label lblDetTitle = new Label("Detalii Selectie");
        lblDetTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        lblDetTitle.setTextFill(Color.web("#7f8c8d"));

        detailName = new Label("Selecteaza un produs");
        detailName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        detailName.setWrapText(true);
        detailName.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        detailPrice = new Label("");
        detailPrice.setFont(Font.font("Segoe UI", 24));
        detailPrice.setTextFill(Color.web("#27ae60"));

        detailExtra = new Label();
        detailExtra.setStyle("-fx-font-size: 14px; -fx-text-fill: #555;");

        StackPane iconPlaceholder = new StackPane();
        iconPlaceholder.setPrefSize(100, 100);
        iconPlaceholder.setMaxSize(100, 100);
        iconPlaceholder.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 50;");
        Label iconLabel = new Label("🍽");
        iconLabel.setStyle("-fx-font-size: 40px;");
        iconPlaceholder.getChildren().add(iconLabel);

        detailsPane.getChildren().addAll(lblDetTitle, iconPlaceholder, detailName, detailPrice, new Separator(), detailExtra);
        root.setRight(detailsPane);

        return root;
    }

    private void styleTable(TableView<?> tv) {
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setStyle("-fx-font-size: 14px; -fx-selection-bar: #d6eaf8; -fx-selection-bar-non-focused: #d6eaf8; -fx-selection-bar-text: black;");
    }


    ///  LOGICA
    ///
    private void applyFilters() {
        String searchText = searchField.getText().toLowerCase().trim();
        String selectedType = typeCombo.getValue();
        boolean onlyVeg = vegCheck.isSelected();
        double minPrice = 0, maxPrice = Double.MAX_VALUE;
        try {
            if (!minPriceField.getText().isEmpty()) minPrice = Double.parseDouble(minPriceField.getText());
            if (!maxPriceField.getText().isEmpty()) maxPrice = Double.parseDouble(maxPriceField.getText());
        } catch (NumberFormatException ignored) {}

        final double fMin = minPrice, fMax = maxPrice;
        List<Product> filtered = allProducts.stream()
                .filter(p -> {
                    if ("Toate".equals(selectedType)) return true;
                    if ("Mancare".equals(selectedType)) return p instanceof Food;
                    return p instanceof Drink;
                })
                .filter(p -> !onlyVeg || p.isVegetarian())
                .filter(p -> p.getPrice() >= fMin && p.getPrice() <= fMax)
                .filter(p -> searchText.isEmpty() || p.getName().toLowerCase().contains(searchText))
                .collect(Collectors.toList());
        table.setItems(FXCollections.observableArrayList(filtered));
    }

    private void showDetails(Product p) {
        if (p == null) return;
        detailName.setText(p.getName());
        detailPrice.setText(String.format("%.2f RON", p.getPrice()));
        if (p instanceof Food) {
            Food f = (Food) p;
            detailExtra.setText("Gramaj: " + f.getWeight() + "g" + (f.isVegetarian() ? "\n🌿 Vegetarian" : ""));
        } else if (p instanceof Drink) {
            detailExtra.setText("Volum: " + ((Drink) p).getVolume() + "ml");
        }
    }
}