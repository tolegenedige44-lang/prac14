package com.example;

import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class StudentTableApp extends Application {

    @Override
    public void start(Stage stage) {

        TableView<Student> table = new TableView<>();

        // Колонка имени
        TableColumn<Student, String> nameColumn =
                new TableColumn<>("Name");

        nameColumn.setCellValueFactory(
                data -> data.getValue().nameProperty());

        // Колонка группы
        TableColumn<Student, String> groupColumn =
                new TableColumn<>("Group");

        groupColumn.setCellValueFactory(
                data -> data.getValue().groupProperty());

        // Колонка GPA
        TableColumn<Student, Number> gpaColumn =
                new TableColumn<>("GPA");

        gpaColumn.setCellValueFactory(
                data -> data.getValue().gpaProperty());

        table.getColumns().addAll(
                nameColumn, groupColumn, gpaColumn);

        // Список студентов
        ObservableList<Student> students =
                FXCollections.observableArrayList(
                        new Student("Alex", "IT-21", 3.8),
                        new Student("John", "IT-22", 3.5),
                        new Student("Anna", "IT-21", 3.9),
                        new Student("Maria", "IT-23", 3.7),
                        new Student("David", "IT-22", 3.2)
                );

        // Фильтрованный список
        FilteredList<Student> filteredStudents =
                new FilteredList<>(students, student -> true);

        table.setItems(filteredStudents);

        // Поле поиска
        TextField searchField = new TextField();
        searchField.setPromptText("Search by name or group...");

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    filteredStudents.setPredicate(student -> {

                        if (newValue == null || newValue.isEmpty()) {
                            return true;
                        }

                        String search = newValue.toLowerCase();

                        return student.getName().toLowerCase()
                                .contains(search)
                                || student.getGroup().toLowerCase()
                                .contains(search);
                    });
                });

        Label title = new Label("Student Management System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        VBox root = new VBox(15, title, searchField, table);
        root.setPadding(new Insets(20));

        stage.setTitle("Prac14 Student Table");
        stage.setScene(new Scene(root, 600, 400));
        stage.show();
    }

    // Класс студента
    public static class Student {

        private final StringProperty name;
        private final StringProperty group;
        private final DoubleProperty gpa;

        public Student(String name, String group, double gpa) {
            this.name = new SimpleStringProperty(name);
            this.group = new SimpleStringProperty(group);
            this.gpa = new SimpleDoubleProperty(gpa);
        }

        public String getName() {
            return name.get();
        }

        public String getGroup() {
            return group.get();
        }

        public StringProperty nameProperty() {
            return name;
        }

        public StringProperty groupProperty() {
            return group;
        }

        public DoubleProperty gpaProperty() {
            return gpa;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
