package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Optional;

public class LoginView {
    private final RestaurantApp app;
    private final UserRepository userRepository;

    public LoginView(RestaurantApp app) {
        this.app = app;
        this.userRepository = new UserRepository();
    }

    public Parent getView() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #2c3e50, #3498db);");

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(350);
        card.setMaxHeight(400);
        card.setPadding(new Insets(40));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 0);"
        );

        Label titleLabel = new Label("La Andrei");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#2c3e50"));

        Label subTitle = new Label("Restaurant Management");
        subTitle.setFont(Font.font("Segoe UI", 14));
        subTitle.setTextFill(Color.web("#7f8c8d"));

        TextField userField = new TextField();
        userField.setPromptText("Utilizator");
        styleField(userField);

        PasswordField passField = new PasswordField();
        passField.setPromptText("Parola");
        styleField(passField);

        Button btnLogin = new Button("LOG IN");
        stylePrimaryButton(btnLogin);
        btnLogin.setDefaultButton(true);

        Separator separator = new Separator();
        separator.setMaxWidth(200);

        Button btnGuest = new Button("Continua ca Vizitator");
        styleSecondaryButton(btnGuest);

        Label msgLabel = new Label();
        msgLabel.setTextFill(Color.RED);

    ///  LOGICA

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
                msgLabel.setText("Credentiale invalide!");
                animateShake(card);
            }
        });

        btnGuest.setOnAction(e -> app.showGuestView());

        card.getChildren().addAll(titleLabel, subTitle, new Label(""), userField, passField, btnLogin, msgLabel, separator, btnGuest);
        root.getChildren().add(card);

        return root;
    }

    private void styleField(TextField field) {
        field.setStyle(
                "-fx-background-color: #ecf0f1; -fx-background-radius: 5; -fx-padding: 10;" +
                        "-fx-font-size: 14px; -fx-border-width: 0;"
        );
        field.setPrefHeight(40);
    }

    private void stylePrimaryButton(Button btn) {
        btn.setStyle(
                "-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold;" +
                        "-fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 14px;"
        );
        btn.setPrefWidth(200);
        btn.setPrefHeight(40);
        // Hover Effect
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 14px;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 14px;"));
    }

    private void styleSecondaryButton(Button btn) {
        btn.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;" +
                        "-fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 14px;"
        );
        btn.setPrefWidth(200);
        btn.setPrefHeight(40);
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 14px;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-size: 14px;"));
    }

    private void animateShake(VBox node) {
        javafx.animation.TranslateTransition tt = new javafx.animation.TranslateTransition(javafx.util.Duration.millis(50), node);
        tt.setByX(10);
        tt.setCycleCount(4);
        tt.setAutoReverse(true);
        tt.play();
    }
}