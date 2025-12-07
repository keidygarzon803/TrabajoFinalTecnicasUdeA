package org.example.trabajofinal;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Trabajofinal extends Application {

    private static final Path DATA_DIR = Paths.get(System.getProperty("user.home"), ".todo_app");
    private static final Path DATA_FILE = DATA_DIR.resolve("tasks.txt");

    private final ObservableList<Task> pendingTasks = FXCollections.observableArrayList();
    private final ObservableList<Task> completedTasks = FXCollections.observableArrayList();

    private ListView<Task> pendingListView;
    private ListView<Task> completedListView;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Gestor de Tareas - JavaFX");

        TextField titleField = new TextField();
        titleField.setPromptText("Título (obligatorio)");

        TextArea descArea = new TextArea();
        descArea.setPromptText("Descripción (opcional)");
        descArea.setPrefRowCount(3);

        Button addButton = new Button("Agregar tarea");
        Button deleteButton = new Button("Eliminar seleccionada");
        Button toggleCompleteButton = new Button("Marcar/Desmarcar completada");

        pendingListView = new ListView<>(pendingTasks);
        pendingListView.setCellFactory(lv -> new TaskCell());
        pendingListView.setPlaceholder(new Label("No hay tareas pendientes"));

        completedListView = new ListView<>(completedTasks);
        completedListView.setCellFactory(lv -> new TaskCell());
        completedListView.setPlaceholder(new Label("No hay tareas completadas"));

        try {
            loadTasks();
        } catch (IOException e) {
            System.err.println("No se pudieron cargar las tareas: " + e.getMessage());
        }

        HBox inputRow = new HBox(10, titleField, addButton);
        HBox.setHgrow(titleField, Priority.ALWAYS);

        VBox left = new VBox(8, new Label("Tareas pendientes"), pendingListView);
        VBox right = new VBox(8, new Label("Tareas completadas"), completedListView);
        VBox.setVgrow(pendingListView, Priority.ALWAYS);
        VBox.setVgrow(completedListView, Priority.ALWAYS);

        HBox lists = new HBox(12, left, right);
        lists.setPrefHeight(400);

        HBox actions = new HBox(10, toggleCompleteButton, deleteButton);

        VBox root = new VBox(10, inputRow, new Label("Descripción:"), descArea, actions, lists);
        root.setPadding(new Insets(12));

        addButton.setOnAction(ev -> {
            String title = titleField.getText().trim();
            String desc = descArea.getText().trim();
            if (title.isEmpty()) {
                Alert a = new Alert(Alert.AlertType.WARNING, "El título es obligatorio.", ButtonType.OK);
                a.showAndWait();
                return;
            }
            Task t = new Task(title, desc, false);
            pendingTasks.add(t);
            titleField.clear();
            descArea.clear();
            saveTasksSilently();
        });

        pendingListView.setOnMouseClicked(ev -> {
            if (ev.getButton() == MouseButton.PRIMARY && ev.getClickCount() == 2) {
                Task sel = pendingListView.getSelectionModel().getSelectedItem();
                if (sel != null) markCompleted(sel);
            }
        });

        completedListView.setOnMouseClicked(ev -> {
            if (ev.getButton() == MouseButton.PRIMARY && ev.getClickCount() == 2) {
                Task sel = completedListView.getSelectionModel().getSelectedItem();
                if (sel != null) unmarkCompleted(sel);
            }
        });

        toggleCompleteButton.setOnAction(ev -> {
            Task sel = pendingListView.getSelectionModel().getSelectedItem();
            if (sel != null) {
                markCompleted(sel);
                return;
            }
            Task sel2 = completedListView.getSelectionModel().getSelectedItem();
            if (sel2 != null) {
                unmarkCompleted(sel2);
            }
        });

        deleteButton.setOnAction(ev -> {
            Task sel = pendingListView.getSelectionModel().getSelectedItem();
            final boolean[] fromPending = {true};

            if (sel == null) {
                sel = completedListView.getSelectionModel().getSelectedItem();
                fromPending[0] = false;
            }
            if (sel == null) return;

            Task finalSel = sel;

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Eliminar la tarea '" + finalSel.title + "'? Esta acción no se puede deshacer.",
                    ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText("Confirmar eliminación");
            confirm.showAndWait().ifPresent(b -> {
                if (b == ButtonType.YES) {
                    if (fromPending[0]) pendingTasks.remove(finalSel); else completedTasks.remove(finalSel);
                    saveTasksSilently();
                }
            });
        });

        ContextMenu cm = new ContextMenu();
        MenuItem miDelete = new MenuItem("Eliminar");
        cm.getItems().add(miDelete);
        miDelete.setOnAction(ev -> {
            Task sel = pendingListView.getSelectionModel().getSelectedItem();
            final boolean[] fromPending = {true};

            if (sel == null) {
                sel = completedListView.getSelectionModel().getSelectedItem();
                fromPending[0] = false;
            }
            if (sel == null) return;

            Task finalSel = sel;
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Eliminar la tarea '" + finalSel.title + "'? Esta acción no se puede deshacer.",
                    ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText("Confirmar eliminación");
            confirm.showAndWait().ifPresent(b -> {
                if (b == ButtonType.YES) {
                    if (fromPending[0]) pendingTasks.remove(finalSel); else completedTasks.remove(finalSel);
                    saveTasksSilently();
                }
            });
        });

        pendingListView.setContextMenu(cm);
        completedListView.setContextMenu(cm);

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        pendingTasks.addListener((javafx.collections.ListChangeListener.Change<? extends Task> c) -> saveTasksSilently());
        completedTasks.addListener((javafx.collections.ListChangeListener.Change<? extends Task> c) -> saveTasksSilently());
    }

    private void markCompleted(Task t) {
        if (pendingTasks.remove(t)) {
            t.completed = true;
            completedTasks.add(t);
            saveTasksSilently();
        }
    }

    private void unmarkCompleted(Task t) {
        if (completedTasks.remove(t)) {
            t.completed = false;
            pendingTasks.add(t);
            saveTasksSilently();
        }
    }

    private void saveTasksSilently() {
        try {
            saveTasks();
        } catch (IOException e) {
            System.err.println("Error guardando tareas: " + e.getMessage());
        }
    }

    private void saveTasks() throws IOException {
        if (!Files.exists(DATA_DIR)) Files.createDirectories(DATA_DIR);
        List<String> lines = new ArrayList<>();
        for (Task t : pendingTasks) lines.add(serializeTask(t));
        for (Task t : completedTasks) lines.add(serializeTask(t));
        Files.write(DATA_FILE, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private void loadTasks() throws IOException {
        pendingTasks.clear();
        completedTasks.clear();
        if (!Files.exists(DATA_FILE)) return;
        List<String> lines = Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            Task t = deserializeTask(line);
            if (t.completed) completedTasks.add(t); else pendingTasks.add(t);
        }
    }

    private String serializeTask(Task t) {
        String escTitle = t.title.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n");
        String escDesc = t.description.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n");
        return t.id + "\t" + escTitle + "\t" + escDesc + "\t" + (t.completed ? "1" : "0");
    }

    private Task deserializeTask(String line) {
        String[] parts = line.split("\t", -1);
        String id = parts.length > 0 ? parts[0] : UUID.randomUUID().toString();
        String title = parts.length > 1 ? unescape(parts[1]) : "";
        String desc = parts.length > 2 ? unescape(parts[2]) : "";
        boolean completed = parts.length > 3 && "1".equals(parts[3]);
        Task t = new Task(title, desc, completed);
        t.id = id;
        return t;
    }

    private String unescape(String s) {
        return s.replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\");
    }

    private static class TaskCell extends ListCell<Task> {
        @Override
        protected void updateItem(Task item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setTooltip(null);
            } else {
                setText(item.title + (item.description.isEmpty() ? "" : " — " + (item.description.length() > 60 ? item.description.substring(0, 60) + "..." : item.description)));
                Tooltip tt = new Tooltip(item.description.isEmpty() ? "(sin descripción)" : item.description);
                setTooltip(tt);
            }
        }
    }

    private static class Task {
        String id;
        String title;
        String description;
        boolean completed;

        Task(String title, String description, boolean completed) {
            this.id = UUID.randomUUID().toString();
            this.title = title;
            this.description = description == null ? "" : description;
            this.completed = completed;
        }

        @Override
        public String toString() {
            return title;
        }
    }
}
