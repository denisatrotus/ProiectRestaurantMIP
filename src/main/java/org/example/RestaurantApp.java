package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class RestaurantApp extends Application {

    private Stage primaryStage;
    private UserRepository userRepository;
    private ProductRepository productRepository;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.userRepository = new UserRepository();
        this.productRepository = new ProductRepository();

        // Initializam date de test (pentru a avea cu ce sa ne logam)
        seedData();

        primaryStage.setTitle("La Andrei - Restaurant Management System");
        showLogin();
        primaryStage.show();
    }

    public void showLogin() {
        LoginView loginView = new LoginView(this);
        Scene scene = new Scene(loginView.getView(), 400, 300);
        primaryStage.setScene(scene);
    }

    public void showGuestView() {
        GuestView guestView = new GuestView(this, productRepository);
        Scene scene = new Scene(guestView.getView(), 1000, 700);
        primaryStage.setScene(scene);
    }

    public void showWaiterView(User user) {
        WaiterView waiterView = new WaiterView(this, user);
        Scene scene = new Scene(waiterView.getView(), 900, 600);
        primaryStage.setScene(scene);
    }

    public void showManagerView(User user) {
        ManagerView managerView = new ManagerView(this);
        Scene scene = new Scene(managerView.getView(), 900, 600);
        primaryStage.setScene(scene);
    }

    // Adaugam si un getter pt stage daca e nevoie de dialogs
    public Stage getStage() { return primaryStage; }

    private void seedData() {
        // Cream useri default daca nu exista
        if (userRepository.findByUsername("admin").isEmpty()) {
            userRepository.save(new User("admin", "admin", UserRole.MANAGER));
            System.out.println("User 'admin' creat.");
        }
        if (userRepository.findByUsername("waiter").isEmpty()) {
            userRepository.save(new User("waiter", "waiter", UserRole.WAITER));
            System.out.println("User 'waiter' creat.");
        }
    }

    @Override
    public void stop() {
        // Inchidem conexiunile la final
        if (productRepository != null) productRepository.close();
        // userRepository nu are close explicit dar e bine sa fim curati
    }

    public static void main(String[] args) {
        launch(args);
    }
}