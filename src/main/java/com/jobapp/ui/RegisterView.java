package com.jobapp.ui;

import com.jobapp.dao.UserDAO;
import com.jobapp.model.User;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

public class RegisterView extends VBox {

    private MainApp mainApp;
    private TextField txtNom, txtPrenom, txtPoste, txtEmail;
    private RadioButton rbHomme, rbFemme;
    private ToggleGroup groupSexe;
    private PasswordField txtPassword;
    private Label lblError;

    public RegisterView(MainApp mainApp) {
        this.mainApp = mainApp;
        setAlignment(Pos.CENTER);
        // The Root VBox centers the Card

        VBox card = new VBox(15);
        card.getStyleClass().add("card");
        card.setMaxWidth(400);
        card.setAlignment(Pos.CENTER);

        Label title = new Label("Inscription RH");
        title.getStyleClass().add("header-label");

        // Champs
        txtNom = new TextField();
        txtNom.setPromptText("Nom");
        txtPrenom = new TextField();
        txtPrenom.setPromptText("Prénom");

        // Sexe Radio Buttons
        Label lblSexe = new Label("Sexe:");
        rbHomme = new RadioButton("Homme");
        rbFemme = new RadioButton("Femme");
        groupSexe = new ToggleGroup();
        rbHomme.setToggleGroup(groupSexe);
        rbFemme.setToggleGroup(groupSexe);
        rbHomme.setSelected(true);

        HBox boxSexe = new HBox(15, lblSexe, rbHomme, rbFemme);
        boxSexe.setAlignment(Pos.CENTER);

        txtPoste = new TextField();
        txtPoste.setPromptText("Poste (ex: RH Manager)");
        txtEmail = new TextField();
        txtEmail.setPromptText("Email");
        txtPassword = new PasswordField();
        txtPassword.setPromptText("Mot de passe");

        Button btnRegister = new Button("S'inscrire");
        btnRegister.setMaxWidth(Double.MAX_VALUE);
        btnRegister.setOnAction(e -> handleRegister());

        Button btnBack = new Button("Retour Connexion");
        btnBack.getStyleClass().add("button-link");
        btnBack.setOnAction(e -> mainApp.showLoginView());

        lblError = new Label();
        lblError.getStyleClass().add("error-label");

        card.getChildren().addAll(title, txtNom, txtPrenom, boxSexe, txtPoste, txtEmail, txtPassword, btnRegister,
                btnBack, lblError);

        getChildren().add(card);
    }

    private void handleRegister() {
        if (txtNom.getText().isEmpty() || txtEmail.getText().isEmpty() || txtPassword.getText().isEmpty()) {
            lblError.setText("Champs obligatoires manquants.");
            return;
        }

        String sexe = rbHomme.isSelected() ? "Homme" : "Femme";

        User user = new User(
                txtNom.getText(),
                txtPrenom.getText(),
                sexe,
                txtPoste.getText(),
                txtEmail.getText(),
                txtPassword.getText());

        UserDAO dao = new UserDAO();
        try {
            if (dao.register(user)) {
                // Success
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Succès");
                alert.setHeaderText(null);
                alert.setContentText("Compte créé ! Veuillez vous connecter.");
                alert.showAndWait();
                mainApp.showLoginView();
            } else {
                lblError.setText("Erreur lors de l'inscription.");
            }
        } catch (SQLException e) {
            lblError.setText("Erreur (Email déjà utilisé ?): " + e.getMessage());
        }
    }
}
