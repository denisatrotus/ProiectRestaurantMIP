package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class WaiterView {
    private final RestaurantApp app;
    private final User currentUser;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OfferService offerService;

    // State
    private int selectedTable = 1;
    // Lista de date (obiectele reale)
    private ObservableList<OrderItem> currentCart = FXCollections.observableArrayList();

    // Elemente UI care trebuie actualizate
    private Label totalLabel;
    private ListView<String> cartListView;

    public WaiterView(RestaurantApp app, User user) {
        this.app = app;
        this.currentUser = user;
        this.productRepository = new ProductRepository();
        this.orderRepository = new OrderRepository();
        this.offerService = new OfferService();
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // --- TOP: Info & Table Selection ---
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #ddd;");

        Label userLabel = new Label("Ospătar: " + currentUser.getUsername());
        userLabel.setStyle("-fx-font-weight: bold;");

        ComboBox<Integer> tableSelector = new ComboBox<>();
        for(int i=1; i<=10; i++) tableSelector.getItems().add(i);
        tableSelector.setValue(1);
        tableSelector.setOnAction(e -> selectedTable = tableSelector.getValue());

        Button btnLogout = new Button("Logout");
        btnLogout.setOnAction(e -> app.showLogin());

        // Tab pentru istoric
        Button btnHistory = new Button("Istoricul Meu");
        btnHistory.setOnAction(e -> showMyHistory());

        topBar.getChildren().addAll(userLabel, new Separator(), new Label("Masa:"), tableSelector, new Region(), btnLogout, btnHistory);
        HBox.setHgrow(topBar.getChildren().get(4), Priority.ALWAYS);
        root.setTop(topBar);

        // --- CENTER: Product List ---
        TableView<Product> productTable = new TableView<>();
        List<Product> products = productRepository.findAll();

        TableColumn<Product, String> nameCol = new TableColumn<>("Produs");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));

        TableColumn<Product, String> priceCol = new TableColumn<>("Preț");
        priceCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPrice() + " RON"));

        productTable.getColumns().addAll(nameCol, priceCol);
        productTable.setItems(FXCollections.observableArrayList(products));
        productTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Dublu click adauga in cos
        productTable.setRowFactory(tv -> {
            TableRow<Product> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (! row.isEmpty()) ) {
                    addToCart(row.getItem());
                }
            });
            return row;
        });

        root.setCenter(productTable);

        // --- RIGHT: Cart & Totals ---
        VBox rightPane = new VBox(10);
        rightPane.setPrefWidth(320); // Putin mai lat pentru butoane
        rightPane.setPadding(new Insets(10));
        rightPane.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #ccc;");

        Label cartTitle = new Label("Comanda Curentă");
        cartTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        // Initializam ListView
        cartListView = new ListView<>();

        // --- BUTOANE GESTIUNE COS ---

        // 1. Buton Golire Totala
        Button btnClear = new Button("Golește Tot");
        btnClear.setOnAction(e -> {
            currentCart.clear();
            refreshCartUI();
        });

        // 2. Buton Eliminare Produs Selectat (NOU)
        Button btnRemoveItem = new Button("Elimină Produs");
        btnRemoveItem.setStyle("-fx-background-color: #ffc107;"); // Galben/Portocaliu de avertisment
        btnRemoveItem.setOnAction(e -> removeSelectedItem());

        // Le punem unul langa altul
        HBox cartActions = new HBox(10, btnRemoveItem, btnClear);
        cartActions.setAlignment(Pos.CENTER);

        Button btnSend = new Button("TRIMITE COMANDA");
        btnSend.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSend.setMaxWidth(Double.MAX_VALUE);
        btnSend.setOnAction(e -> finalizeOrder());

        totalLabel = new Label("TOTAL: 0.00 RON");
        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        rightPane.getChildren().addAll(cartTitle, cartListView, totalLabel, cartActions, new Separator(), btnSend);
        root.setRight(rightPane);

        return root;
    }

    // --- METODE LOGICE ---

    private void addToCart(Product p) {
        // Adaugam o noua linie in cos
        currentCart.add(new OrderItem(p, 1));
        refreshCartUI();
    }

    // NOU: Metoda pentru stergerea unui singur produs
    private void removeSelectedItem() {
        int selectedIndex = cartListView.getSelectionModel().getSelectedIndex();

        if (selectedIndex < 0) {
            new Alert(Alert.AlertType.WARNING, "Selectează un produs din listă pentru a-l șterge!").show();
            return;
        }

        // Verificam daca indexul selectat apartine produselor manuale sau reducerilor automate
        // Reducerile sunt afisate DUPA produsele din currentCart
        if (selectedIndex >= currentCart.size()) {
            new Alert(Alert.AlertType.WARNING, "Nu poți șterge reducerile automate!\nAcestea se recalculează singure.").show();
            return;
        }

        // Stergem produsul din lista de date
        currentCart.remove(selectedIndex);

        // Reimprospatam interfata (se vor recalcula si reducerile)
        refreshCartUI();
    }

    private void refreshCartUI() {
        cartListView.getItems().clear();
        float subtotal = 0;

        // 1. Adaugam produsele fizice in lista vizuala
        for (OrderItem item : currentCart) {
            cartListView.getItems().add(item.toString());
            subtotal += item.getLineTotal();
        }

        // 2. Calculam si afisam reducerile (OfferService)
        List<OrderItem> discounts = offerService.calculateDiscounts(new ArrayList<>(currentCart));
        for (OrderItem d : discounts) {
            cartListView.getItems().add(d.toString()); // Apare ca text in lista
            subtotal += d.getLineTotal(); // Scade din total
        }

        totalLabel.setText(String.format("TOTAL: %.2f RON", subtotal));
    }

    private void finalizeOrder() {
        if (currentCart.isEmpty()) return;

        RestaurantOrder order = new RestaurantOrder(selectedTable, currentUser);

        // Adaugam produsele fizice
        for (OrderItem item : currentCart) {
            order.addItem(item);
        }

        // Adaugam reducerile ca linii persistente in DB
        List<OrderItem> discounts = offerService.calculateDiscounts(new ArrayList<>(currentCart));
        float total = 0;
        for (OrderItem item : currentCart) total += item.getLineTotal();

        for (OrderItem d : discounts) {
            order.addItem(d);
            total += d.getLineTotal();
        }

        order.setFinalTotal(total);
        orderRepository.save(order);

        new Alert(Alert.AlertType.INFORMATION, "Comandă trimisă la bucătărie!").show();
        currentCart.clear();
        refreshCartUI();
    }

    private void showMyHistory() {
        Stage historyStage = new Stage();
        TableView<RestaurantOrder> table = new TableView<>();

        List<RestaurantOrder> myOrders = orderRepository.findByUser(currentUser);

        // Col 1: ID
        TableColumn<RestaurantOrder, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(String.valueOf(c.getValue().getId())));
        idCol.setPrefWidth(50);

        // Col 2: Data
        TableColumn<RestaurantOrder, String> dateCol = new TableColumn<>("Data");
        dateCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getOrderTime().format(java.time.format.DateTimeFormatter.ofPattern("dd-MM HH:mm"))
        ));

        // --- COL 3: PRODUSE (NOU) ---
        TableColumn<RestaurantOrder, String> productsCol = new TableColumn<>("Produse Comandate");
        productsCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getProductsSummary()));
        productsCol.setPrefWidth(300); // O facem mai lată să încapă textul
        // ----------------------------

        // Col 4: Total
        TableColumn<RestaurantOrder, String> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f RON", c.getValue().getFinalTotal())));

        table.getColumns().addAll(idCol, dateCol, productsCol, totalCol);
        table.setItems(FXCollections.observableArrayList(myOrders));

        Scene scene = new Scene(table, 700, 500); // Am mărit puțin fereastra
        historyStage.setTitle("Istoricul Meu");
        historyStage.setScene(scene);
        historyStage.show();
    }
}
