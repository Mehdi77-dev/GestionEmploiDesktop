package com.jobapp.ui;

import com.jobapp.dao.OffreDAO;
import com.jobapp.model.Offre;
import com.jobapp.model.User;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.File;
import java.sql.SQLException;
import java.util.Map;

public class MainApp extends Application {

    private OffreDAO offreDAO = new OffreDAO();
    private TableView<Offre> table = new TableView<>();
    private ObservableList<Offre> masterData = FXCollections.observableArrayList();
    private FilteredList<Offre> filteredData;

    // Form fields
    private TextField txtTitre = new TextField();
    private TextField txtDescription = new TextField();
    private ComboBox<String> cmbVille = new ComboBox<>();
    private TextField txtSalaire = new TextField();
    private TextField txtContact = new TextField();
    private TextArea txtCompetences = new TextArea();

    private TextField txtSearch = new TextField();
    private Label lblStatus = new Label();
    private PieChart pieChart = new PieChart();

    private Stage primaryStage;
    private User currentUser;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("DevEmploi - Gestion RH");
        showLoginView();
        primaryStage.show();
    }

    public void showLoginView() {
        LoginView loginView = new LoginView(this);
        Scene scene = new Scene(loginView, 600, 500);
        // Force default styles + my custom styles
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public void showRegisterView() {
        RegisterView registerView = new RegisterView(this);
        Scene scene = new Scene(registerView, 600, 600);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public void showProfileView(User user) {
        this.currentUser = user;
        ProfileView profileView = new ProfileView(this, user);
        Scene scene = new Scene(profileView, 800, 700);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public void showDashboard(User user) {
        this.currentUser = user;

        // 1. DATA SETUP
        filteredData = new FilteredList<>(masterData, p -> true);

        // 2. COMPONENTS
        setupTable();
        setupSearch();
        setupFormComponents();

        // 3. LAYOUT PARTS

        // --- TOP HEADER ---
        // --- TOP HEADER ---
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(10, 30, 10, 30));
        header.getStyleClass().add("header-bar");
        header.setSpacing(20);

        Label titleLbl = new Label("DevEmploi");
        titleLbl.getStyleClass().add("header-label");
        titleLbl.setStyle("-fx-padding: 0; -fx-effect: null;"); // Override effect for header context if needed

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Profile Icon (Top Right)
        HBox profileContainer = createProfileIcon(user);

        header.getChildren().addAll(titleLbl, spacer, profileContainer);
        // ------------------

        // Left Pane (Form only)
        VBox leftPane = new VBox(15);
        leftPane.setPadding(new Insets(20));
        leftPane.getStyleClass().add("sidebar"); // CSS class instead of inline style
        leftPane.setPrefWidth(350);

        // Form
        VBox formBox = createFormBox();

        // ScrollPane for form
        ScrollPane formScroll = new ScrollPane(formBox);
        formScroll.setFitToWidth(true);
        formScroll.getStyleClass().add("transparent-scroll"); // CSS class

        VBox.setVgrow(formScroll, Priority.ALWAYS);

        // Buttons
        HBox buttonBox = createButtonBox();

        leftPane.getChildren().addAll(new Label("Gestion des Offres"), formScroll, buttonBox, lblStatus);

        // Center Content
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabList = new Tab("LISTE DES OFFRES");
        VBox centerBox = new VBox(10);
        centerBox.setPadding(new Insets(20));

        HBox searchBox = new HBox(10, txtSearch, createSelectAllButton());
        HBox.setHgrow(txtSearch, Priority.ALWAYS);

        centerBox.getChildren().addAll(searchBox, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        tabList.setContent(centerBox);

        Tab tabStats = new Tab("STATISTIQUES");
        StackPane statsPane = new StackPane(pieChart);
        statsPane.setPadding(new Insets(20));
        tabStats.setContent(statsPane);

        tabPane.getTabs().addAll(tabList, tabStats);

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == tabStats) {
                updateStatistics();
            }
        });

        // 4. MAIN LAYOUT
        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setLeft(leftPane);
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1200, 750);
        try {
            scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        } catch (Exception e) {
        }

        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();

        // Load Initial Data
        loadData();

        // Welcome Popup
        showWelcomePopup(user);
    }

    private void showWelcomePopup(User user) {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("Connexion Réussie");
        alert.setHeaderText(null);

        Label label = new Label("Bienvenue " + user.getPrenom() + " !");
        label.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        label.setAlignment(Pos.CENTER);

        VBox content = new VBox(label);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(40));
        content.setMinSize(350, 200);

        alert.getDialogPane().setContent(content);

        // Only Close button (X), hide standard buttons area
        alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        Node closeBtn = alert.getDialogPane().lookupButton(ButtonType.CLOSE);
        if (closeBtn != null) {
            closeBtn.setVisible(false);
            closeBtn.setManaged(false);
        }

        alert.show();
    }

    private HBox createProfileIcon(User user) {
        ImageView icon = new ImageView();
        icon.setFitWidth(40);
        icon.setFitHeight(40);
        icon.setPreserveRatio(false);

        // Circle Clip
        Circle clip = new Circle(20, 20, 20);
        icon.setClip(clip);

        // Load Image
        if (user.getPhotoPath() != null && !user.getPhotoPath().isEmpty()) {
            try {
                File file = new File(user.getPhotoPath());
                if (file.exists()) {
                    icon.setImage(new Image(file.toURI().toString()));
                } else {
                    icon.setImage(new Image("https://ui-avatars.com/api/?name=" + user.getPrenom()));
                }
            } catch (Exception e) {
                icon.setImage(new Image("https://ui-avatars.com/api/?name=" + user.getPrenom()));
            }
        } else {
            // Random background color for professional look
            icon.setImage(
                    new Image("https://ui-avatars.com/api/?name=" + user.getPrenom() + "&background=0D8ABC&color=fff"));
        }

        // Dropdown Menu
        ContextMenu contentMenu = new ContextMenu();

        MenuItem itemProfile = new MenuItem("Voir mon profil");
        itemProfile.setOnAction(e -> showProfileView(user));

        MenuItem itemLogout = new MenuItem("Se déconnecter");
        itemLogout.setStyle("-fx-text-fill: red;");
        itemLogout.setOnAction(e -> showLoginView());

        contentMenu.getItems().addAll(itemProfile, new SeparatorMenuItem(), itemLogout);

        // Interaction: Hover or Click
        // User asked "pose juste son cursor sur l icon l application lui donne le
        // choix" (Hover)
        HBox container = new HBox(icon);
        container.setAlignment(Pos.CENTER);
        container.setCursor(javafx.scene.Cursor.HAND);

        // Simple Hover logic: show menu
        container.setOnMouseEntered(e -> {
            if (!contentMenu.isShowing()) {
                contentMenu.show(container, javafx.geometry.Side.BOTTOM, 0, 0);
            }
        });

        // Also click just in case
        container.setOnMouseClicked(e -> {
            contentMenu.show(container, javafx.geometry.Side.BOTTOM, 0, 0);
        });

        return container;
    }

    private void setupFormComponents() {
        if (cmbVille.getItems().isEmpty()) {
            cmbVille.getItems().addAll(
                    "Paris", "Lyon", "Marseille", "Toulouse", "Nice", "Nantes",
                    "Strasbourg", "Montpellier", "Bordeaux", "Lille", "Rennes", "Reims");
        }
        cmbVille.setPromptText("Sélectionner une ville");
        cmbVille.setMaxWidth(Double.MAX_VALUE);

        txtCompetences.setPromptText("- Java\n- SQL\n- Anglais");
        txtCompetences.setPrefRowCount(4);
        txtCompetences.setWrapText(true);
    }

    private void setupTable() {
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        table.getColumns().clear();

        TableColumn<Offre, String> colTitre = new TableColumn<>("TITRE");
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));

        TableColumn<Offre, String> colVille = new TableColumn<>("VILLE");
        colVille.setCellValueFactory(new PropertyValueFactory<>("ville"));

        TableColumn<Offre, String> colSalaire = new TableColumn<>("SALAIRE");
        colSalaire.setCellValueFactory(
                cellData -> new SimpleStringProperty(String.format("%.2f €", cellData.getValue().getSalaire())));

        table.getColumns().addAll(colTitre, colVille, colSalaire);
        table.setItems(filteredData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
            }
        });
    }

    private void setupSearch() {
        txtSearch.setPromptText("Rechercher par Titre ou Ville...");
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(offre -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                if (offre.getTitre().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (offre.getVille().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });
    }

    private Button createSelectAllButton() {
        Button btn = new Button("TOUT SÉLECTIONNER");
        btn.setOnAction(e -> table.getSelectionModel().selectAll());
        return btn;
    }

    private VBox createFormBox() {
        VBox box = new VBox(15);

        txtTitre.setPromptText("Titre de l'offre");
        txtDescription.setPromptText("Description courte");
        txtSalaire.setPromptText("Salaire mensuel");
        txtContact.setPromptText("Contact Recruteur");

        box.getChildren().addAll(
                new Label("Titre"), txtTitre,
                new Label("Description"), txtDescription,
                new Label("Ville"), cmbVille,
                new Label("Salaire"), txtSalaire,
                new Label("Compétences"), txtCompetences,
                new Label("Contact"), txtContact);
        return box;
    }

    private HBox createButtonBox() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER);

        Button btnAdd = new Button("AJOUTER");
        Button btnUpdate = new Button("MODIFIER");
        Button btnDelete = new Button("SUPPRIMER");
        Button btnClear = new Button("VIDER");

        btnAdd.setOnAction(e -> addOffre());
        btnUpdate.setOnAction(e -> updateOffre());
        btnDelete.setOnAction(e -> deleteOffre());
        btnClear.setOnAction(e -> clearForm());

        FlowPane flow = new FlowPane(10, 10);
        flow.setAlignment(Pos.CENTER);
        flow.getChildren().addAll(btnAdd, btnUpdate, btnDelete, btnClear);

        box.getChildren().add(flow);
        return box;
    }

    private void updateStatistics() {
        try {
            Map<String, Integer> stats = offreDAO.getOffreCountsByCity();
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            stats.forEach((ville, count) -> pieData.add(new PieChart.Data(ville + " (" + count + ")", count)));
            pieChart.setData(pieData);
            pieChart.setTitle("Répartition par Ville");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadData() {
        try {
            masterData.clear();
            masterData.addAll(offreDAO.getAll());
            lblStatus.setText("Système prêt.");
        } catch (SQLException e) {
            lblStatus.setText("Erreur DB: " + e.getMessage());
        }
    }

    private void addOffre() {
        try {
            Offre o = new Offre(
                    txtTitre.getText(),
                    txtDescription.getText(),
                    cmbVille.getValue(),
                    Double.parseDouble(txtSalaire.getText()),
                    txtContact.getText(),
                    txtCompetences.getText());
            offreDAO.add(o);
            loadData();
            clearForm();
            lblStatus.setText("Offre ajoutée.");
        } catch (Exception e) {
            lblStatus.setText("Erreur: " + e.getMessage());
        }
    }

    private void updateOffre() {
        Offre selected = table.getSelectionModel().getSelectedItem();
        if (selected == null)
            return;
        try {
            selected.setTitre(txtTitre.getText());
            selected.setDescription(txtDescription.getText());
            selected.setVille(cmbVille.getValue());
            selected.setSalaire(Double.parseDouble(txtSalaire.getText()));
            selected.setContactRecruteur(txtContact.getText());
            selected.setCompetences(txtCompetences.getText());
            offreDAO.update(selected);
            loadData();
            clearForm();
            lblStatus.setText("Offre mise à jour.");
        } catch (Exception e) {
            lblStatus.setText("Erreur: " + e.getMessage());
        }
    }

    private void deleteOffre() {
        ObservableList<Offre> selectedItems = table.getSelectionModel().getSelectedItems();
        if (selectedItems.isEmpty())
            return;

        try {
            for (Offre selected : selectedItems) {
                offreDAO.delete(selected.getId());
            }
            loadData();
            clearForm();
            lblStatus.setText(selectedItems.size() + " offre(s) supprimée(s).");
        } catch (SQLException e) {
            lblStatus.setText("Erreur suppression: " + e.getMessage());
        }
    }

    private void clearForm() {
        txtTitre.clear();
        txtDescription.clear();
        cmbVille.getSelectionModel().clearSelection();
        txtSalaire.clear();
        txtContact.clear();
        txtCompetences.clear();
        table.getSelectionModel().clearSelection();
    }

    private void populateForm(Offre o) {
        txtTitre.setText(o.getTitre());
        txtDescription.setText(o.getDescription());
        cmbVille.setValue(o.getVille());
        txtSalaire.setText(String.valueOf(o.getSalaire()));
        txtContact.setText(o.getContactRecruteur());
        txtCompetences.setText(o.getCompetences());
    }
}
