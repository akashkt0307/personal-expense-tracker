package com.expense.tracker;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

public class ExpenseTrackerApp extends Application {

    private static final String DB_URL = "jdbc:sqlite:database/expenses.db";

    private final ObservableList<String> transactions =
            FXCollections.observableArrayList();

    private Label balanceLabel = new Label("Balance: ₹0.00");
    private Label incomeLabel = new Label("Income: ₹0.00");
    private Label expenseLabel = new Label("Expenses: ₹0.00");

    private double income = 0;
    private double expenses = 0;

    @Override
    public void start(Stage stage) {
        createDatabase();

        Label heading = new Label("PERSONAL EXPENSE TRACKER");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField description = new TextField();
        description.setPromptText("Enter description");

        TextField amount = new TextField();
        amount.setPromptText("Enter amount");

        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Income", "Expense");
        type.setValue("Expense");

        Button addButton = new Button("Add Transaction");

        ListView<String> history = new ListView<>(transactions);
        history.setPrefHeight(250);

        addButton.setOnAction(e -> {
            try {
                String desc = description.getText().trim();
                double value = Double.parseDouble(amount.getText());

                if (desc.isEmpty() || value <= 0) {
                    showAlert("Enter a valid description and amount.");
                    return;
                }

                String selectedType = type.getValue();
                saveTransaction(desc, value, selectedType);

                if (selectedType.equals("Income")) {
                    income += value;
                } else {
                    expenses += value;
                }

                updateDashboard();
                transactions.add(selectedType + " | " + desc +
                        " | ₹" + String.format("%.2f", value) +
                        " | " + LocalDate.now());

                description.clear();
                amount.clear();

            } catch (NumberFormatException ex) {
                showAlert("Please enter a valid amount.");
            }
        });

        VBox dashboard = new VBox(10, incomeLabel, expenseLabel, balanceLabel);
        dashboard.setPadding(new Insets(15));
        dashboard.setStyle("-fx-background-color: #e8f0fe;");

        VBox form = new VBox(10, description, amount, type, addButton);
        form.setPadding(new Insets(15));

        VBox root = new VBox(15, heading, dashboard,
                new Label("Add Transaction"), form,
                new Label("Transaction History"), history);

        root.setPadding(new Insets(20));

        loadTransactions();

        Scene scene = new Scene(root, 600, 650);
        stage.setTitle("Personal Expense Tracker");
        stage.setScene(scene);
        stage.show();
    }

    private void createDatabase() {
        try (Connection con = DriverManager.getConnection(DB_URL);
             Statement stmt = con.createStatement()) {

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS transactions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    description TEXT NOT NULL,
                    amount REAL NOT NULL,
                    type TEXT NOT NULL,
                    date TEXT NOT NULL
                )
                """);

        } catch (SQLException e) {
            showAlert("Database error: " + e.getMessage());
        }
    }

    private void saveTransaction(String desc, double amount, String type) {
        String sql = """
            INSERT INTO transactions(description, amount, type, date)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection con = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, desc);
            ps.setDouble(2, amount);
            ps.setString(3, type);
            ps.setString(4, LocalDate.now().toString());
            ps.executeUpdate();

        } catch (SQLException e) {
            showAlert("Could not save transaction: " + e.getMessage());
        }
    }

    private void loadTransactions() {
        String sql = "SELECT description, amount, type, date FROM transactions";

        try (Connection con = DriverManager.getConnection(DB_URL);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String desc = rs.getString("description");
                double amount = rs.getDouble("amount");
                String type = rs.getString("type");
                String date = rs.getString("date");

                if (type.equals("Income")) {
                    income += amount;
                } else {
                    expenses += amount;
                }

                transactions.add(type + " | " + desc +
                        " | ₹" + String.format("%.2f", amount) +
                        " | " + date);
            }

            updateDashboard();

        } catch (SQLException e) {
            showAlert("Could not load transactions: " + e.getMessage());
        }
    }

    private void updateDashboard() {
        incomeLabel.setText("Income: ₹" + String.format("%.2f", income));
        expenseLabel.setText("Expenses: ₹" + String.format("%.2f", expenses));
        balanceLabel.setText("Balance: ₹" +
                String.format("%.2f", income - expenses));
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Personal Expense Tracker");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
