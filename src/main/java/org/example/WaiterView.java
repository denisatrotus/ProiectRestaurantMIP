package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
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

    private int selectedTable = 1;
    private ObservableList<OrderItem> currentCart = FXCollections.observableArrayList();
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
        root.setStyle("-fx-background-color: #ecf0f1;");

        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.setStyle("-fx-background-color: #2c3e50; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 5, 0, 0, 2);");

        Label userLabel = new Label("👤 " + currentUser.getUsername());
        userLabel.setTextFill(Color.WHITE);
        userLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        Label tableLabel = new Label(" | Masa:");
        tableLabel.setTextFill(Color.WHITE); // O facem albă direct aici, curat

        ComboBox<Integer> tableSelector = new ComboBox<>();
        for(int i=1; i<=10; i++) tableSelector.getItems().add(i);
        tableSelector.setValue(1);
        tableSelector.setStyle("-fx-font-size: 14px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");
        btnLogout.setOnAction(e -> app.showLogin());

        Button btnHistory = new Button("Istoricul Meu");
        btnHistory.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-cursor: hand;");
        btnHistory.setOnAction(e -> showMyHistory());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(userLabel, tableLabel, tableSelector, spacer, btnHistory, btnLogout);

        root.setTop(topBar);

        TableView<Product> productTable = new TableView<>();
        productTable.setStyle("-fx-font-size: 14px;");

        TableColumn<Product, String> nameCol = new TableColumn<>("Produs");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));

        TableColumn<Product, String> priceCol = new TableColumn<>("Pret");
        priceCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPrice() + " RON"));
        priceCol.setStyle("-fx-alignment: CENTER-RIGHT; -fx-font-weight: bold; -fx-text-fill: #2980b9;");

        productTable.getColumns().addAll(nameCol, priceCol);
        productTable.setItems(FXCollections.observableArrayList(productRepository.findAll()));
        productTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        productTable.setRowFactory(tv -> {
            TableRow<Product> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) addToCart(row.getItem());
            });
            return row;
        });

        VBox centerBox = new VBox(productTable);
        centerBox.setPadding(new Insets(15));
        VBox.setVgrow(productTable, Priority.ALWAYS);
        root.setCenter(centerBox);

        VBox rightPane = new VBox(15);
        rightPane.setPrefWidth(350);
        rightPane.setPadding(new Insets(15));
        rightPane.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-width: 0 0 0 1;");

        Label cartTitle = new Label("Comanda Curenta");
        cartTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        cartTitle.setTextFill(Color.web("#2c3e50"));

        cartListView = new ListView<>();
        cartListView.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");
        VBox.setVgrow(cartListView, Priority.ALWAYS);

        totalLabel = new Label("TOTAL: 0.00 RON");
        totalLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        totalLabel.setTextFill(Color.web("#e67e22"));
        totalLabel.setMaxWidth(Double.MAX_VALUE);
        totalLabel.setAlignment(Pos.CENTER_RIGHT);

        Button btnRemove = new Button("Sterge Produs");
        btnRemove.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnRemove.setMaxWidth(Double.MAX_VALUE);
        btnRemove.setOnAction(e -> removeSelectedItem());

        Button btnClear = new Button("Goleste Tot");
        btnClear.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-cursor: hand;");
        btnClear.setMaxWidth(Double.MAX_VALUE);
        btnClear.setOnAction(e -> { currentCart.clear(); refreshCartUI(); });

        HBox actions = new HBox(10, btnRemove, btnClear);
        HBox.setHgrow(btnRemove, Priority.ALWAYS);
        HBox.setHgrow(btnClear, Priority.ALWAYS);

        Button btnSend = new Button("✅ TRIMITE COMANDA");
        btnSend.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 15;");
        btnSend.setMaxWidth(Double.MAX_VALUE);
        btnSend.setOnAction(e -> finalizeOrder());

        rightPane.getChildren().addAll(cartTitle, cartListView, totalLabel, new Separator(), actions, btnSend);
        root.setRight(rightPane);

        return root;
    }

    private void addToCart(Product p) {
        currentCart.add(new OrderItem(p, 1));
        refreshCartUI();
    }

    private void removeSelectedItem() {
        int idx = cartListView.getSelectionModel().getSelectedIndex();
        if (idx < 0) { new Alert(Alert.AlertType.WARNING, "Selecteaza un produs!").show(); return; }
        if (idx >= currentCart.size()) { new Alert(Alert.AlertType.WARNING, "Nu poti șterge reducerile!").show(); return; }
        currentCart.remove(idx);
        refreshCartUI();
    }

    private void refreshCartUI() {
        cartListView.getItems().clear();
        float subtotal = 0;
        for (OrderItem item : currentCart) {
            cartListView.getItems().add(String.format("%-20s ... %6.2f", item.getProduct().getName(), item.getLineTotal()));
            subtotal += item.getLineTotal();
        }
        List<OrderItem> discounts = offerService.calculateDiscounts(new ArrayList<>(currentCart));
        for (OrderItem d : discounts) {
            cartListView.getItems().add("   " + d.toString());
            subtotal += d.getLineTotal();
        }
        totalLabel.setText(String.format("TOTAL: %.2f RON", subtotal));
    }

    private void finalizeOrder() {
        if (currentCart.isEmpty()) return;
        RestaurantOrder order = new RestaurantOrder(selectedTable, currentUser);
        for (OrderItem item : currentCart) order.addItem(item);
        List<OrderItem> discounts = offerService.calculateDiscounts(new ArrayList<>(currentCart));
        float total = 0;
        for (OrderItem item : currentCart) total += item.getLineTotal();
        for (OrderItem d : discounts) { order.addItem(d); total += d.getLineTotal(); }
        order.setFinalTotal(total);
        orderRepository.save(order);
        new Alert(Alert.AlertType.INFORMATION, "Comanda trimisa!").show();
        currentCart.clear();
        refreshCartUI();
    }

    private void showMyHistory() {
        Stage s = new Stage();
        TableView<RestaurantOrder> t = new TableView<>();
        List<RestaurantOrder> l = orderRepository.findByUser(currentUser);

        TableColumn<RestaurantOrder, String> c1 = new TableColumn<>("Data");
        c1.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getOrderTime().toString()));
        TableColumn<RestaurantOrder, String> c2 = new TableColumn<>("Produse");
        c2.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getProductsSummary()));
        c2.setPrefWidth(300);
        TableColumn<RestaurantOrder, String> c3 = new TableColumn<>("Total");
        c3.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", c.getValue().getFinalTotal())));

        t.getColumns().addAll(c1, c2, c3);
        t.setItems(FXCollections.observableArrayList(l));
        Scene sc = new Scene(t, 600, 400);
        s.setTitle("Istoric Personal"); s.setScene(sc); s.show();
    }
}