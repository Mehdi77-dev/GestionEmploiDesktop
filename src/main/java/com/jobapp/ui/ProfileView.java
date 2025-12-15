package com.jobapp.ui;

import com.jobapp.dao.UserDAO;
import com.jobapp.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;

public class ProfileView extends VBox {

    private MainApp mainApp;
    private User user;

    private ImageView profileImageView;
    private TextField txtNom, txtPrenom, txtEmail;
    private PasswordField txtPassword;
    private Label lblError;
    private String tempPhotoPath;

    public ProfileView(MainApp mainApp, User user) {
        this.mainApp = mainApp;
        this.user = user;
        this.tempPhotoPath = user.getPhotoPath();

        setAlignment(Pos.TOP_CENTER);
        setSpacing(20);
        setPadding(new Insets(40));
        setStyle("-fx-background-color: #f4f6f8;");

        // Header
        Label title = new Label("Mon Profil");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: #2c3e50;");

        // --- Photo Section ---
        VBox photoBox = new VBox(10);
        photoBox.setAlignment(Pos.CENTER);

        profileImageView = new ImageView();
        profileImageView.setFitWidth(150);
        profileImageView.setFitHeight(150);
        profileImageView.setPreserveRatio(false); // Force square
        Circle clip = new Circle(75, 75, 75);
        profileImageView.setClip(clip);
        updateImageDisplay();

        Button btnUpload = new Button("Changer la photo");
        btnUpload.setStyle("-fx-background-color: #ecf0f1; -fx-text-fill: #2c3e50; -fx-border-color: #bdc3c7;");
        btnUpload.setOnAction(e -> handleUploadPhoto());

        photoBox.getChildren().addAll(profileImageView, btnUpload);

        // --- Form Section ---
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);
        grid.setMaxWidth(500);

        txtNom = new TextField(user.getNom());
        txtPrenom = new TextField(user.getPrenom());
        txtEmail = new TextField(user.getEmail());
        txtPassword = new PasswordField();
        txtPassword.setText(user.getPassword()); // Pre-fill current password

        addFormField(grid, "Nom :", txtNom, 0);
        addFormField(grid, "Prénom :", txtPrenom, 1);
        addFormField(grid, "Email :", txtEmail, 2);
        addFormField(grid, "Mot de passe :", txtPassword, 3);

        // --- Actions ---
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button btnSave = new Button("Sauvegarder");
        btnSave.setPrefWidth(150);
        btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSave.setOnAction(e -> handleSave());

        Button btnCancel = new Button("Annuler");
        btnCancel.setPrefWidth(150);
        btnCancel.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        btnCancel.setOnAction(e -> mainApp.showDashboard(user)); // Return without saving

        buttonBox.getChildren().addAll(btnSave, btnCancel);

        lblError = new Label();
        lblError.setStyle("-fx-text-fill: red;");

        getChildren().addAll(title, photoBox, grid, buttonBox, lblError);
    }

    private void addFormField(GridPane grid, String labelText, Control field, int row) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: #555;");
        field.setPrefHeight(35);
        grid.add(label, 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }

    private void updateImageDisplay() {
        if (tempPhotoPath != null && !tempPhotoPath.isEmpty()) {
            try {
                File file = new File(tempPhotoPath);
                if (file.exists()) {
                    profileImageView.setImage(new Image(file.toURI().toString()));
                } else {
                    profileImageView.setImage(new Image("https://ui-avatars.com/api/?name=" + user.getPrenom()));
                }
            } catch (Exception e) {
                profileImageView.setImage(new Image("https://ui-avatars.com/api/?name=" + user.getPrenom()));
            }
        } else {
            profileImageView.setImage(new Image("https://ui-avatars.com/api/?name=" + user.getPrenom()));
        }
    }

    private void handleUploadPhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg"));
        File selectedFile = fileChooser.showOpenDialog(getScene().getWindow());
        if (selectedFile != null) {
            try {
                File destDir = new File("user_images");
                if (!destDir.exists())
                    destDir.mkdirs();

                String newFileName = "user_" + user.getId() + "_" + System.currentTimeMillis() + ".jpg";
                File destFile = new File(destDir, newFileName);

                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                this.tempPhotoPath = destFile.getAbsolutePath();
                updateImageDisplay();
            } catch (Exception e) {
                lblError.setText("Erreur upload: " + e.getMessage());
            }
        }
    }

    private void handleSave() {
        if (txtNom.getText().isEmpty() || txtPrenom.getText().isEmpty() ||
                txtEmail.getText().isEmpty() || txtPassword.getText().isEmpty()) {
            lblError.setText("Tous les champs sont obligatoires.");
            return;
        }

        user.setNom(txtNom.getText());
        user.setPrenom(txtPrenom.getText());
        user.setEmail(txtEmail.getText());
        user.setPassword(txtPassword.getText());
        user.setPhotoPath(tempPhotoPath); // Confirm photo change

        UserDAO dao = new UserDAO();
        try {
            if (dao.updateUser(user)) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Succès");
                alert.setContentText("Modifications enregistrées !");
                alert.showAndWait();
                mainApp.showDashboard(user);
            } else {
                lblError.setText("Erreur lors de la mise à jour.");
            }
        } catch (SQLException e) {
            lblError.setText("Erreur DB: " + e.getMessage());
        }
    }
}
