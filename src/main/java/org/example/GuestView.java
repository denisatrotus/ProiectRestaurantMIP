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

    // UI Elements
    private TableView<Product> table;
    private List<Product> allProducts; // Lista completa din memorie (sursa pentru stream)

    // Filters
    private TextField searchField;
    private ComboBox<String> typeCombo;
    private CheckBox vegCheck;
    private TextField minPriceField, maxPriceField;

    // Details Panel
    private Label detailName, detailPrice, detailDesc, detailExtra;

    public GuestView(RestaurantApp app, ProductRepository productRepository) {
        this.app = app;
        this.productRepository = productRepository;
        // Incarcam datele o singura data
        this.allProducts = productRepository.findAll();
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        // --- TOP: Header & Filters ---
        VBox topContainer = new VBox(10);

        // Header cu buton Back
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Button btnBack = new Button("← Înapoi");
        btnBack.setOnAction(e -> app.showLogin());
        Label title = new Label("Meniu Restaurant");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        header.getChildren().addAll(btnBack, title);

        // Filtre
        HBox filters = new HBox(15);
        filters.setAlignment(Pos.CENTER_LEFT);
        filters.setPadding(new Insets(10));
        filters.setStyle("-fx-background-color: #e9ecef; -fx-background-radius: 5;");

        searchField = new TextField();
        searchField.setPromptText("Caută produs...");

        typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Toate", "Mâncare", "Băutură");
        typeCombo.setValue("Toate");

        vegCheck = new CheckBox("Doar Vegetarian");

        minPriceField = new TextField();
        minPriceField.setPromptText("Min RON");
        minPriceField.setPrefWidth(70);

        maxPriceField = new TextField();
        maxPriceField.setPromptText("Max RON");
        maxPriceField.setPrefWidth(70);

        Button btnFilter = new Button("Aplică Filtre");
        btnFilter.setOnAction(e -> applyFilters());

        // Adaugam filtrele pe bara
        filters.getChildren().addAll(
                new Label("Caută:"), searchField,
                new Label("Tip:"), typeCombo,
                vegCheck,
                new Label("Preț:"), minPriceField, new Label("-"), maxPriceField,
                btnFilter
        );

        topContainer.getChildren().addAll(header, filters);
        root.setTop(topContainer);

        // --- CENTER: Tabel Produse ---
        table = new TableView<>();

        TableColumn<Product, String> nameCol = new TableColumn<>("Nume");
        nameCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getName()));

        TableColumn<Product, String> catCol = new TableColumn<>("Categorie");
        catCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getCategory()));

        TableColumn<Product, String> priceCol = new TableColumn<>("Preț");
        priceCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f RON", cell.getValue().getPrice())));

        table.getColumns().addAll(nameCol, catCol, priceCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Populare initiala
        table.setItems(FXCollections.observableArrayList(allProducts));

        // Listener Selectie
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> showDetails(newVal));

        root.setCenter(table);

        // --- RIGHT: Detalii Produs ---
        VBox detailsPane = new VBox(15);
        detailsPane.setPrefWidth(250);
        detailsPane.setPadding(new Insets(10));
        detailsPane.setStyle("-fx-border-color: #ccc; -fx-border-width: 0 0 0 1;");
        detailsPane.setAlignment(Pos.TOP_CENTER);

        Label lblDetTitle = new Label("Detalii Produs");
        lblDetTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        detailName = new Label("-");
        detailName.setFont(Font.font("Arial", 14));

        detailPrice = new Label("-");
        detailPrice.setTextFill(Color.GREEN);

        detailDesc = new Label();
        detailDesc.setWrapText(true);

        detailExtra = new Label(); // Gramaj sau Volum

        detailsPane.getChildren().addAll(lblDetTitle, detailName, detailPrice, new Separator(), detailExtra, detailDesc);
        root.setRight(detailsPane);

        return root;
    }

    // --- LOGICA DE FILTRARE (STREAMS API) ---
    private void applyFilters() {
        String searchText = searchField.getText().toLowerCase().trim();
        String selectedType = typeCombo.getValue();
        boolean onlyVeg = vegCheck.isSelected();

        // Parsare preturi (cu tratare erori)
        double minPrice = 0;
        double maxPrice = Double.MAX_VALUE;
        try {
            if (!minPriceField.getText().isEmpty()) minPrice = Double.parseDouble(minPriceField.getText());
            if (!maxPriceField.getText().isEmpty()) maxPrice = Double.parseDouble(maxPriceField.getText());
        } catch (NumberFormatException e) {
            // Ignoram valorile invalide
        }

        final double finalMin = minPrice;
        final double finalMax = maxPrice;

        List<Product> filtered = allProducts.stream()
                // 1. Filtrare Tip
                .filter(p -> {
                    if ("Toate".equals(selectedType)) return true;
                    if ("Mâncare".equals(selectedType)) return p instanceof Food;
                    if ("Băutură".equals(selectedType)) return p instanceof Drink;
                    return true;
                })
                // 2. Filtrare Vegetarian
                .filter(p -> !onlyVeg || p.isVegetarian())
                // 3. Filtrare Pret
                .filter(p -> p.getPrice() >= finalMin && p.getPrice() <= finalMax)
                // 4. Cautare Nume (Optional usage inspired check)
                .filter(p -> {
                    if (searchText.isEmpty()) return true;
                    return p.getName().toLowerCase().contains(searchText);
                })
                .collect(Collectors.toList());

        table.setItems(FXCollections.observableArrayList(filtered));
    }

    private void showDetails(Product p) {
        if (p == null) {
            detailName.setText("-");
            detailPrice.setText("-");
            detailExtra.setText("");
            return;
        }

        detailName.setText(p.getName());
        detailPrice.setText(String.format("%.2f RON", p.getPrice()));

        if (p instanceof Food) {
            Food f = (Food) p;
            detailExtra.setText("Gramaj: " + f.getWeight() + "g" + (f.isVegetarian() ? "\n(Vegetarian)" : ""));
        } else if (p instanceof Drink) {
            Drink d = (Drink) p;
            detailExtra.setText("Volum: " + d.getVolume() + "ml");
        }
    }
}