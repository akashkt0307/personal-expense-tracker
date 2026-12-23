package com.expense.tracker;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;
import java.io.File;

public class ExpenseTrackerApp extends Application {

    private static final String DB_URL = "jdbc:sqlite:database/expenses.db";

    private final ObservableList<Transaction> transactions =
            FXCollections.observableArrayList();

    private Label incomeLabel = new Label();
    private Label expenseLabel = new Label();
    private Label balanceLabel = new Label();

    private TextField descriptionField = new TextField();
    private TextField amountField = new TextField();
    private ComboBox<String> typeBox = new ComboBox<>();
    private DatePicker datePicker = new DatePicker(LocalDate.now());

    private TableView<Transaction> table = new TableView<>();
    private int selectedId = -1;

    @Override
    public void start(Stage stage) {

        new File("database").mkdirs();
        createDatabase();

        Label heading = new Label("PERSONAL EXPENSE TRACKER");
        heading.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #17365D;");

        incomeLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #16803C;");
        expenseLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #D13B3B;");
        balanceLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #17365D;");

        VBox incomeCard = createCard("TOTAL INCOME", incomeLabel);
        VBox expenseCard = createCard("TOTAL EXPENSESssssssssssssssssss", expenseLabel);
        VBox balanceCard = createCard("CURRENT BALANCE", balanceLabel);

        HBox dashboard = new HBox(15, incomeCard, expenseCard, balanceCard);
        dashboard.setAlignment(Pos.CENTER);
        HBox.setHgrow(incomeCard, Priority.ALWAYS);
        HBox.setHgrow(expenseCard, Priority.ALWAYS);
        HBox.setHgrow(balanceCard, Priority.ALWAYS);

        descriptionField.setPromptText("Enter descriptionssssssss");
        amountField.setPromptText("Enter amount");
        typeBox.getItems().addAll("Income", "Expense");
        typeBox.setValue("Expense");

        datePicker.setMaxWidth(Double.MAX_VALUE);
        descriptionField.setMaxWidth(Double.MAX_VALUE);
        amountField.setMaxWidth(Double.MAX_VALUE);
        typeBox.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);

        form.add(new Label("Description"), 0, 0);
        form.add(descriptionField, 1, 0);
        form.add(new Label("Amount (INR)"), 0, 1);
        form.add(amountField, 1, 1);
        form.add(new Label("Type"), 0, 2);
        form.add(typeBox, 1, 2);
        form.add(new Label("Date"), 0, 3);
        form.add(datePicker, 1, 3);

        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(110);
        ColumnConstraints inputColumn = new ColumnConstraints();
        inputColumn.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelColumn, inputColumn);

        Button addButton = new Button("Add Transaction");
        Button updateButton = new Button("Update Selected");
        Button deleteButton = new Button("Delete Selected");
        Button clearButton = new Button("Clear");

        addButton.setStyle("-fx-background-color: #16803C; -fx-text-fill: white;");
        updateButton.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white;");
        deleteButton.setStyle("-fx-background-color: #D13B3B; -fx-text-fill: white;");

        addButton.setOnAction(e -> addTransaction());
        updateButton.setOnAction(e -> updateTransaction());
        deleteButton.setOnAction(e -> deleteTransaction());
        clearButton.setOnAction(e -> clearForm());

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton, clearButton);
        buttons.setAlignment(Pos.CENTER_LEFT);
        VBox formCard = new VBox(15,
                new Label("ADD / EDIT TRANSACTION"), form, buttons);
        formCard.setPadding(new Insets(20));
        formCard.setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        TableColumn<Transaction, String> descriptionColumn =
                new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getDescription()));

        TableColumn<Transaction, String> amountColumn =
                new TableColumn<>("Amount (INR)");
        amountColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleStringProperty(
                        String.format("%.2f", cell.getValue().getAmount())));

        TableColumn<Transaction, String> typeColumn =
                new TableColumn<>("Type");
        typeColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getType()));

        TableColumn<Transaction, String> dateColumn =
                new TableColumn<>("Date");
        dateColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getDate()));

        table.getColumns().addAll(
                descriptionColumn, amountColumn, typeColumn, dateColumn);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setItems(transactions);
        table.setPlaceholder(new Label("No transactions added yet."));
        table.setPrefHeight(300);

        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedId = newValue.getId();
                        descriptionField.setText(newValue.getDescription());
                        amountField.setText(String.valueOf(newValue.getAmount()));
                        typeBox.setValue(newValue.getType());
                        datePicker.setValue(LocalDate.parse(newValue.getDate()));
                    }
                });

        VBox historyCard = new VBox(12,
                new Label("TRANSACTION HISTORY"), table);
        historyCard.setPadding(new Insets(20));
        historyCard.setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        VBox content = new VBox(20, heading, dashboard, formCard, historyCard);
        content.setPadding(new Insets(25));
        content.setStyle("-fx-background-color: #F2F5FA;");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #F2F5FA;");

        Scene scene = new Scene(scrollPane, 1050, 750);

        stage.setTitle("Personal Expense Tracker");
        stage.setMinWidth(750);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.setMaximized(true);

        loadTransactions();
        updateDashboard();

        stage.show();
    }

    private VBox createCard(String title, Label value) {
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B;");

        VBox card = new VBox(12, heading, value);
        card.setPadding(new Insets(20));
        card.setMinHeight(100);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12;");
        return card;
    }

    private void createDatabase() {
        String sql = """
            CREATE TABLE IF NOT EXISTS transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                description TEXT NOT NULL,
                amount REAL NOT NULL,
                type TEXT NOT NULL,
                date TEXT NOT NULL
            )
            """;

        try (Connection con = DriverManager.getConnection(DB_URL);
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            showAlert("Database error: " + e.getMessage());
        }
    }

    private void addTransaction() {
        if (!validateForm()) return;

        String sql = """
            INSERT INTO transactions(description, amount, type, date)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection con = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, descriptionField.getText().trim());
            ps.setDouble(2, Double.parseDouble(amountField.getText().trim()));
            ps.setString(3, typeBox.getValue());
            ps.setString(4, datePicker.getValue().toString());

            ps.executeUpdate();
            refreshData();
            clearForm();

        } catch (SQLException e) {
            showAlert("Could not save transaction: " + e.getMessage());
        }
    }

    private void updateTransaction() {
        if (selectedId == -1) {
            showAlert("Please select a transaction from the history.");
            return;
        }

        if (!validateForm()) return;

        String sql = """
            UPDATE transactions
            SET description = ?, amount = ?, type = ?, date = ?
            WHERE id = ?
            """;

        try (Connection con = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, descriptionField.getText().trim());
            ps.setDouble(2, Double.parseDouble(amountField.getText().trim()));
            ps.setString(3, typeBox.getValue());
            ps.setString(4, datePicker.getValue().toString());
            ps.setInt(5, selectedId);

            ps.executeUpdate();
            refreshData();
            clearForm();

        } catch (SQLException e) {
            showAlert("Could not update transaction: " + e.getMessage());
        }
    }

    private void deleteTransaction() {
        Transaction selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Please select a transaction to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Transaction");
        confirm.setHeaderText("Delete selected transaction?");
        confirm.setContentText(selected.getDescription());

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try (Connection con = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM transactions WHERE id = ?")) {

            ps.setInt(1, selected.getId());
            ps.executeUpdate();

            refreshData();
            clearForm();

        } catch (SQLException e) {
            showAlert("Could not delete transaction: " + e.getMessage());
        }
    }

    private boolean validateForm() {
        String description = descriptionField.getText().trim();
        String amountText = amountField.getText().trim();

        if (description.isEmpty()) {
            showAlert("Please enter a description.");
            return false;
        }

        try {
            double amount = Double.parseDouble(amountText);
            if (!Double.isFinite(amount) || amount <= 0) {
                showAlert("Amount must be a positive number.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Please enter a valid amount.");
            return false;
        }

        if (typeBox.getValue() == null || datePicker.getValue() == null) {
            showAlert("Please select a transaction type and date.");
            return false;
        }

        return true;
    }

    private void loadTransactions() {
        transactions.clear();

        String sql = """
            SELECT id, description, amount, type, date
            FROM transactions
            ORDER BY date DESC, id DESC
            """;

        try (Connection con = DriverManager.getConnection(DB_URL);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                transactions.add(new Transaction(
                        rs.getInt("id"),
                        rs.getString("description"),
                        rs.getDouble("amount"),
                        rs.getString("type"),
                        rs.getString("date")
                ));
            }

        } catch (SQLException e) {
            showAlert("Could not load transactions: " + e.getMessage());
        }
    }

    private void refreshData() {
        loadTransactions();
        updateDashboard();
    }

    private void updateDashboard() {
        double income = 0;
        double expenses = 0;

        for (Transaction transaction : transactions) {
            if ("Income".equals(transaction.getType())) {
                income += transaction.getAmount();
            } else {
                expenses += transaction.getAmount();
            }
        }

        incomeLabel.setText(String.format("INR %.2f", income));
        expenseLabel.setText(String.format("INR %.2f", expenses));
        balanceLabel.setText(String.format("INR %.2f", income - expenses));
    }

    private void clearForm() {
        descriptionField.clear();
        amountField.clear();
        typeBox.setValue("Expense");
        datePicker.setValue(LocalDate.now());
        selectedId = -1;
        table.getSelectionModel().clearSelection();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Personal Expense Tracker");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Transaction {
        private final int id;
        private final String description;
        private final double amount;
        private final String type;
        private final String date;

        public Transaction(int id, String description, double amount,
                           String type, String date) {
            this.id = id;
            this.description = description;
            this.amount = amount;
            this.type = type;
            this.date = date;
        }

        public int getId() { return id; }
        public String getDescription() { return description; }
        public double getAmount() { return amount; }
        public String getType() { return type; }
        public String getDate() { return date; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
