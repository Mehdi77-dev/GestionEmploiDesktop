package com.jobapp.ui;

import com.jobapp.dao.UserDAO;
import com.jobapp.model.User;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

public class LoginView extends VBox {

    private MainApp mainApp;
    private TextField txtEmail;
    private PasswordField txtPassword;
    private Label lblError;

    public LoginView(MainApp mainApp) {
        this.mainApp = mainApp;
        setAlignment(Pos.CENTER);
        setSpacing(20);
        // Note: We don't set padding here directly if we want the VBox to be full
        // screen centered,
        // but we want the *content* to be in a card.
        // Better approach: This VBox triggers the scene.
        // If we style THIS VBox as a card, the whole window background might be
        // affected if it's the root.
        // Actually, scene root is this VBox.
        // Let's wrap content in a VBox card instead?
        // Or just apply card to a container and center it.

        // Root container (full screen background)
        // setStyle("-fx-background-color: ... "); -> handled by .root in CSS now.

        // Card Container
        VBox card = new VBox(20);
        card.getStyleClass().add("card");
        card.setMaxWidth(400);
        card.setAlignment(Pos.CENTER);

        Label title = new Label("Connexion RH");
        title.getStyleClass().add("header-label"); // Use CSS class

        txtEmail = new TextField();
        txtEmail.setPromptText("Email");

        txtPassword = new PasswordField();
        txtPassword.setPromptText("Mot de passe");

        Button btnLogin = new Button("Se Connecter");
        btnLogin.setMaxWidth(Double.MAX_VALUE); // Full width in card
        btnLogin.setOnAction(e -> handleLogin());

        Button btnRegister = new Button("Créer un compte");
        btnRegister.getStyleClass().add("button-link");
        btnRegister.setOnAction(e -> mainApp.showRegisterView());

        lblError = new Label();
        lblError.getStyleClass().add("error-label");

        card.getChildren().addAll(title, txtEmail, txtPassword, btnLogin, btnRegister, lblError);

        this.getChildren().add(card);
    }

    private void handleLogin() {
        String email = txtEmail.getText();
        String pass = txtPassword.getText();

        if (email.isEmpty() || pass.isEmpty()) {
            lblError.setText("Veuillez remplir tous les champs.");
            return;
        }

        UserDAO dao = new UserDAO();
        try {
            User user = dao.login(email, pass);
            if (user != null) {
                mainApp.showDashboard(user);
            } else {
                lblError.setText("Email ou mot de passe incorrect.");
            }
        } catch (SQLException e) {
            lblError.setText("Erreur technique: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
