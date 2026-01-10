package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.Optional;

public class LoginView {
    private final RestaurantApp app;
    private final UserRepository userRepository;

    public LoginView(RestaurantApp app) {
        this.app = app;
        this.userRepository = new UserRepository();
    }

    public Parent getView() {
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #f0f2f5;");

        Label titleLabel = new Label("Restaurant La Andrei");
        titleLabel.setFont(new Font("Arial", 24));

        // Formular Login
        TextField userField = new TextField();
        userField.setPromptText("Utilizator");
        userField.setMaxWidth(200);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Parola");
        passField.setMaxWidth(200);

        Button btnLogin = new Button("Autentificare Staff");
        btnLogin.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");
        btnLogin.setDefaultButton(true); // Se activeaza la Enter

        Separator separator = new Separator();
        separator.setMaxWidth(200);

        Button btnGuest = new Button("Continuă ca Vizitator (Guest)");
        btnGuest.setStyle("-fx-background-color: #28a745; -fx-text-fill: white;");

        Label msgLabel = new Label();
        msgLabel.setTextFill(Color.RED);

        // Actiuni
        btnLogin.setOnAction(e -> {
            String u = userField.getText();
            String p = passField.getText();

            Optional<User> userOpt = userRepository.findByUsername(u);
            if (userOpt.isPresent() && userOpt.get().getPassword().equals(p)) {
                User user = userOpt.get();
                if (user.getRole() == UserRole.MANAGER) {
                    app.showManagerView(user);
                } else {
                    app.showWaiterView(user);
                }
            } else {
                msgLabel.setText("Credențiale invalide!");
            }
        });

        btnGuest.setOnAction(e -> app.showGuestView());

        layout.getChildren().addAll(titleLabel, new Label("Staff Login"), userField, passField, btnLogin, msgLabel, separator, btnGuest);
        return layout;
    }
}