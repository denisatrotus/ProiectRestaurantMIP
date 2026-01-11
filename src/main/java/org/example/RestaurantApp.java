package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class RestaurantApp extends Application {

    private Stage primaryStage;
    private UserRepository userRepository;
    private ProductRepository productRepository;
    private OrderRepository orderRepository;

    private Scene globalScene;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        this.userRepository = new UserRepository();
        this.productRepository = new ProductRepository();
        this.orderRepository = new OrderRepository();

        seedData();

        primaryStage.setTitle("La Andrei - Restaurant Management System");

        LoginView loginView = new LoginView(this);

        globalScene = new Scene(loginView.getView(), 1280, 720);

        primaryStage.setScene(globalScene);

        primaryStage.setMaximized(true);

        primaryStage.show();
    }


    public void showLogin() {
        LoginView loginView = new LoginView(this);
        globalScene.setRoot(loginView.getView());
    }

    public void showGuestView() {
        GuestView guestView = new GuestView(this, productRepository);
        globalScene.setRoot(guestView.getView());
    }

    public void showWaiterView(User user) {
        WaiterView waiterView = new WaiterView(this, user);
        globalScene.setRoot(waiterView.getView());
    }

    public void showManagerView(User user) {
        ManagerView managerView = new ManagerView(this);
        globalScene.setRoot(managerView.getView());
    }

    private void seedData() {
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
        if (productRepository != null) productRepository.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}