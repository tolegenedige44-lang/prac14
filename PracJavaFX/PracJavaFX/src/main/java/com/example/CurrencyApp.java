package com.example;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.*;
import java.util.List;
import java.util.concurrent.Executors;

public class CurrencyApp extends Application {

    private final TableView<CurrencyDto> table = new TableView<>();
    private final ProgressBar progressBar = new ProgressBar(0);
    private final Button syncButton = new Button("Синхронизировать");
    private final Label status = new Label("Готов к работе");

    private final HttpClient client = HttpClient.newHttpClient();

    @Override
    public void start(Stage stage) {

        TableColumn<CurrencyDto, String> nameCol =
                new TableColumn<>("Валюта");

        nameCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().name()));

        TableColumn<CurrencyDto, String> rateCol =
                new TableColumn<>("Курс к USD");

        rateCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().rate()));

        table.getColumns().addAll(nameCol, rateCol);

        progressBar.setMaxWidth(Double.MAX_VALUE);

        syncButton.setOnAction(e -> synchronize());

        VBox root = new VBox(15,
                new Label("Мониторинг валют"),
                syncButton,
                progressBar,
                status,
                table
        );

        root.setStyle("-fx-padding: 25;");

        stage.setTitle("Practical Work 9 - JavaFX");
        stage.setScene(new Scene(root, 600, 400));
        stage.show();
    }

    private void synchronize() {

        Task<List<CurrencyDto>> task = new Task<>() {

            @Override
            protected List<CurrencyDto> call() throws Exception {

                updateMessage("Подключение к серверу...");
                updateProgress(-1, 1);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(
                                "https://open.er-api.com/v6/latest/USD"))
                        .timeout(java.time.Duration.ofSeconds(15))
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 200) {
                    throw new RuntimeException(
                            "HTTP ошибка: " + response.statusCode());
                }

                String json = response.body();

                String[] currencies = {"EUR", "KZT", "RUB", "GBP", "JPY"};

                return java.util.Arrays.stream(currencies)
                        .map(currency -> {
                            String marker = "\"" + currency + "\":";
                            int index = json.indexOf(marker);

                            if (index < 0) {
                                throw new RuntimeException(
                                        "Нет курса " + currency);
                            }

                            int start = index + marker.length();
                            int end = start;

                            while (end < json.length()
                                    && "0123456789.".indexOf(
                                    json.charAt(end)) >= 0) {
                                end++;
                            }

                            return new CurrencyDto(
                                    currency,
                                    json.substring(start, end)
                            );
                        })
                        .toList();
            }
        };

        syncButton.disableProperty().bind(task.runningProperty());
        progressBar.progressProperty().bind(task.progressProperty());
        status.textProperty().bind(task.messageProperty());

        task.setOnSucceeded(e -> {
            table.getItems().setAll(task.getValue());
            status.textProperty().unbind();
            status.setText("Данные успешно загружены!");
            progressBar.progressProperty().unbind();
            syncButton.disableProperty().unbind();
        });

        task.setOnFailed(e -> {
            status.textProperty().unbind();
            status.setText("Ошибка загрузки");
            progressBar.progressProperty().unbind();
            syncButton.disableProperty().unbind();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Не удалось загрузить валюты");
            alert.setContentText(task.getException().getMessage());
            alert.showAndWait();
        });

        Thread.ofVirtual().start(task);
    }

    public record CurrencyDto(String name, String rate) {}

    public static void main(String[] args) {
        launch(args);
    }
}
