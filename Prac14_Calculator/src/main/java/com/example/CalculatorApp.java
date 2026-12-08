package com.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CalculatorApp extends Application {

    private final TextField display = new TextField("0");

    private double firstNumber = 0;
    private String operator = "";
    private boolean startNewNumber = true;

    @Override
    public void start(Stage stage) {

        display.setEditable(false);
        display.setAlignment(Pos.CENTER_RIGHT);
        display.setStyle("-fx-font-size: 26px;");
        display.setPrefHeight(65);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);

        String[][] buttons = {
                {"7", "8", "9", "/"},
                {"4", "5", "6", "*"},
                {"1", "2", "3", "-"},
                {"C", "0", "=", "+"}
        };

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {

                String value = buttons[row][col];

                Button button = new Button(value);
                button.setPrefSize(75, 65);
                button.setStyle("-fx-font-size: 20px;");

                button.setOnAction(e -> handleButton(value));

                grid.add(button, col, row);
            }
        }

        VBox root = new VBox(12, display, grid);
        root.setPadding(new Insets(15));
        root.setAlignment(Pos.CENTER);

        stage.setTitle("Prac14 Calculator");
        stage.setScene(new Scene(root, 350, 370));
        stage.show();
    }

    private void handleButton(String value) {

        if (value.matches("[0-9]")) {

            if (startNewNumber || display.getText().equals("0")
                    || display.getText().equals("Ошибка")) {
                display.setText(value);
                startNewNumber = false;
            } else {
                display.appendText(value);
            }

            return;
        }

        if (value.equals("C")) {
            display.setText("0");
            firstNumber = 0;
            operator = "";
            startNewNumber = true;
            return;
        }

        if (value.equals("=")) {

            if (operator.isEmpty()) {
                return;
            }

            double secondNumber =
                    Double.parseDouble(display.getText());

            double result;

            switch (operator) {
                case "+" -> result = firstNumber + secondNumber;
                case "-" -> result = firstNumber - secondNumber;
                case "*" -> result = firstNumber * secondNumber;

                case "/" -> {
                    if (secondNumber == 0) {
                        display.setText("Ошибка");
                        operator = "";
                        startNewNumber = true;
                        return;
                    }

                    result = firstNumber / secondNumber;
                }

                default -> {
                    return;
                }
            }

            display.setText(String.valueOf(result));
            operator = "";
            startNewNumber = true;

            return;
        }

        firstNumber = Double.parseDouble(display.getText());
        operator = value;
        startNewNumber = true;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
