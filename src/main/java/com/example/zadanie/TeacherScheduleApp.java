package com.example.zadanie;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TeacherScheduleApp extends Application {

    private TableView<Lesson> lessonTable = new TableView<>();
    private ObservableList<Lesson> lessons = FXCollections.observableArrayList();
    private TableView<Duty> dutyTable = new TableView<>();
    private ObservableList<Duty> duties = FXCollections.observableArrayList();
    private Label timeLabel = new Label();
    private Label currentLessonLabel = new Label();
    private Label dutyStatusLabel = new Label();
    private Gson gson;
    private final String FILE_NAME = "schedule.json";
    private final String DUTY_FILE_NAME = "duties.json";

    private final Map<String, String> lessonTimes = new LinkedHashMap<>();

    {
        lessonTimes.put("Lekcja 0 (07:10-07:55)", "07:10-07:55");
        lessonTimes.put("Lekcja 1 (08:00-08:45)", "08:00-08:45");
        lessonTimes.put("Lekcja 2 (08:50-09:35)", "08:50-09:35");
        lessonTimes.put("Lekcja 3 (09:45-10:30)", "09:45-10:30");
        lessonTimes.put("Lekcja 4 (10:40-11:25)", "10:40-11:25");
        lessonTimes.put("Lekcja 5 (11:40-12:25)", "11:40-12:25");
        lessonTimes.put("Lekcja 6 (12:35-13:20)", "12:35-13:20");
        lessonTimes.put("Lekcja 7 (13:35-14:20)", "13:35-14:20");
        lessonTimes.put("Lekcja 8 (14:25-15:10)", "14:25-15:10");
        lessonTimes.put("Lekcja 9 (15:15-16:00)", "15:15-16:00");
        lessonTimes.put("Lekcja 10 (16:05-16:50)", "16:05-16:50");
        lessonTimes.put("Lekcja 11 (16:55-17:40)", "16:55-17:40");
        lessonTimes.put("Lekcja 12 (17:45-18:30)", "17:45-18:30");
    }

    @Override
    public void start(Stage stage) {

        gson = new GsonBuilder()
                .registerTypeAdapter(LocalTime.class, new TypeAdapter<LocalTime>() {
                    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
                    @Override
                    public void write(JsonWriter out, LocalTime value) throws java.io.IOException {
                        out.value(value.format(formatter));
                    }
                    @Override
                    public LocalTime read(JsonReader in) throws java.io.IOException {
                        return LocalTime.parse(in.nextString(), formatter);
                    }
                })
                .setPrettyPrinting()
                .create();

        loadLessons();
        loadDuties();

        VBox root = new VBox(15);
        root.setPadding(new Insets(15));

        Label title = new Label("📘 Plan nauczyciela");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #005cb8;");

        TableColumn<Lesson, String> numberCol = new TableColumn<>("Nr lekcji");
        numberCol.setCellValueFactory(d -> d.getValue().lessonNumberProperty());
        TableColumn<Lesson, String> dayCol = new TableColumn<>("Dzień");
        dayCol.setCellValueFactory(d -> d.getValue().dayProperty());
        TableColumn<Lesson, String> subjectCol = new TableColumn<>("Przedmiot");
        subjectCol.setCellValueFactory(d -> d.getValue().subjectProperty());

        subjectCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String subject, boolean empty) {
                super.updateItem(subject, empty);
                if (empty || subject == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Lesson lesson = getTableView().getItems().get(getIndex());
                    String className = lesson.getClassName();
                    String icon = "";

                    if (subject.toLowerCase().contains("mobil")) icon = "📱 ";
                    else if (subject.toLowerCase().contains("desk")) icon = "💻 ";
                    else if (subject.toLowerCase().contains("baza")) icon = "🗃 ";
                    else icon = "📘 ";

                    setText(icon + subject + " (" + className + ")");
                    setStyle("-fx-text-fill: #005cb8; -fx-font-weight: bold;");
                }
            }
        });
        TableColumn<Lesson, String> timeCol = new TableColumn<>("Godziny");
        timeCol.setCellValueFactory(d -> d.getValue().timeProperty());
        TableColumn<Lesson, String> roomCol = new TableColumn<>("Sala");
        roomCol.setCellValueFactory(d -> d.getValue().roomProperty());
        TableColumn<Lesson, String> classCol = new TableColumn<>("Klasa");
        classCol.setCellValueFactory(d -> d.getValue().classNameProperty());

        lessonTable.getColumns().addAll(numberCol, dayCol, subjectCol, timeCol, roomCol, classCol);
        lessonTable.setItems(lessons);
        lessonTable.setPlaceholder(new Label("Brak lekcji"));

        Button addLessonBtn = new Button("➕ Dodaj lekcję");
        addLessonBtn.setOnAction(e -> openAddLessonWindow());
        Button removeLessonBtn = new Button("❌ Usuń lekcję");
        removeLessonBtn.setOnAction(e -> {
            Lesson selected = lessonTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                lessons.remove(selected);
                saveLessons();
            }
        });
        HBox lessonButtons = new HBox(10, addLessonBtn, removeLessonBtn);
        VBox lessonBoxVBox = new VBox(5, lessonTable, lessonButtons);

        TableColumn<Duty, String> dutyDayCol = new TableColumn<>("Dzień");
        dutyDayCol.setCellValueFactory(d -> d.getValue().dayProperty());
        TableColumn<Duty, String> dutyTimeCol = new TableColumn<>("Godzina");
        dutyTimeCol.setCellValueFactory(d -> d.getValue().timeProperty());
        TableColumn<Duty, String> dutyFloorCol = new TableColumn<>("Piętro");
        dutyFloorCol.setCellValueFactory(d -> d.getValue().floorProperty());

        dutyTable.getColumns().addAll(dutyDayCol, dutyTimeCol, dutyFloorCol);
        dutyTable.setItems(duties);
        dutyTable.setPlaceholder(new Label("Brak dyżurów"));

        Button addDutyBtn = new Button("➕ Dodaj dyżur");
        addDutyBtn.setOnAction(e -> openAddDutyWindow());
        Button removeDutyBtn = new Button("❌ Usuń dyżur");
        removeDutyBtn.setOnAction(e -> {
            Duty selected = dutyTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                duties.remove(selected);
                saveDuties();
            }
        });
        HBox dutyButtons = new HBox(10, addDutyBtn, removeDutyBtn);
        VBox dutyBoxVBox = new VBox(5, dutyButtons, dutyTable);

        VBox statusBox = new VBox(5, timeLabel, currentLessonLabel, dutyStatusLabel);
        statusBox.setPadding(new Insets(10));

        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateStatus()));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();

        root.getChildren().addAll(title, lessonBoxVBox, statusBox, dutyBoxVBox);

        Scene scene = new Scene(root, 1050, 700);
        stage.setScene(scene);
        stage.setTitle("Plan nauczyciela");
        stage.show();
    }

    private void openAddLessonWindow() {
        Stage addStage = new Stage();
        addStage.setTitle("Dodaj lekcję");

        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);
        grid.setPadding(new Insets(15));
        grid.setAlignment(Pos.CENTER);

        ComboBox<String> dayBox = new ComboBox<>();
        dayBox.getItems().addAll("Poniedziałek", "Wtorek", "Środa", "Czwartek", "Piątek");

        ComboBox<String> lessonBox = new ComboBox<>();
        lessonBox.getItems().addAll(lessonTimes.keySet());

        TextField subjectField = new TextField();
        subjectField.setPromptText("Przedmiot");
        TextField classField = new TextField();
        classField.setPromptText("Klasa");
        TextField roomField = new TextField();
        roomField.setPromptText("Sala");

        Button saveBtn = new Button("💾 Zapisz lekcję");
        saveBtn.setOnAction(e -> {
            if (dayBox.getValue() == null || lessonBox.getValue() == null || subjectField.getText().isEmpty())
                return;
            String day = dayBox.getValue();
            String time = lessonTimes.get(lessonBox.getValue());
            String subject = subjectField.getText();
            String className = classField.getText();
            String room = roomField.getText();
            int num = new ArrayList<>(lessonTimes.keySet()).indexOf(lessonBox.getValue());
            Lesson lesson = new Lesson(day, subject, time, room, className, num);
            lessons.add(lesson);
            saveLessons();
            addStage.close();
        });

        grid.add(new Label("Dzień:"), 0, 0);
        grid.add(dayBox, 1, 0);
        grid.add(new Label("Lekcja:"), 0, 1);
        grid.add(lessonBox, 1, 1);
        grid.add(new Label("Przedmiot:"), 0, 2);
        grid.add(subjectField, 1, 2);
        grid.add(new Label("Klasa:"), 0, 3);
        grid.add(classField, 1, 3);
        grid.add(new Label("Sala:"), 0, 4);
        grid.add(roomField, 1, 4);
        grid.add(saveBtn, 0, 5, 2, 1);

        addStage.setScene(new Scene(grid, 350, 300));
        addStage.show();
    }

    private void openAddDutyWindow() {
        Stage dutyStage = new Stage();
        dutyStage.setTitle("Dodaj dyżur");

        ComboBox<String> dayBox = new ComboBox<>();
        dayBox.getItems().addAll("Poniedziałek", "Wtorek", "Środa", "Czwartek", "Piątek");
        TextField startField = new TextField();
        startField.setPromptText("Od (np. 10:30)");
        TextField endField = new TextField();
        endField.setPromptText("Do (np. 10:40)");
        TextField floorField = new TextField();
        floorField.setPromptText("Piętro / miejsce");

        Button saveBtn = new Button("💾 Zapisz dyżur");
        saveBtn.setOnAction(e -> {
            try {
                duties.add(new Duty(
                        dayBox.getValue(),
                        LocalTime.parse(startField.getText()),
                        LocalTime.parse(endField.getText()),
                        floorField.getText()
                ));
                saveDuties();
                dutyStage.close();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.WARNING, "Niepoprawny format danych!").showAndWait();
            }
        });

        VBox box = new VBox(10, dayBox, startField, endField, floorField, saveBtn);
        box.setPadding(new Insets(15));
        box.setAlignment(Pos.CENTER);

        dutyStage.setScene(new Scene(box, 300, 250));
        dutyStage.show();
    }

    private void updateStatus() {
        updateCurrentLesson();
        updateCurrentDuty();
    }

    private void updateCurrentDuty() {
        LocalDateTime now = LocalDateTime.now();
        DayOfWeek today = now.getDayOfWeek();
        LocalTime time = now.toLocalTime();

        Optional<Duty> current = duties.stream()
                .filter(d -> d.dayMatches(today))
                .filter(d -> d.isNow(time))
                .findFirst();

        if (current.isPresent()) {
            dutyStatusLabel.setText("🟢 Trwa dyżur: " + current.get().getFloor());
        } else {
            dutyStatusLabel.setText("");
        }
    }

    private void updateCurrentLesson() {
        LocalDateTime now = LocalDateTime.now();
        DayOfWeek today = now.getDayOfWeek();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm:ss");
        timeLabel.setText("⏰ " + now.format(f));

        Optional<Lesson> current = lessons.stream()
                .filter(l -> l.dayMatches(today))
                .filter(l -> l.isNow(now.toLocalTime()))
                .findFirst();

        if (current.isPresent()) {
            Lesson l = current.get();
            currentLessonLabel.setText("📚 Teraz: " + l.getSubject() + " z klasą " + l.getClassName());
        } else {
            currentLessonLabel.setText("🕒 Brak trwającej lekcji");
        }
    }

    private void saveLessons() {
        try (FileWriter writer = new FileWriter(FILE_NAME)) {
            List<Map<String, Object>> list = new ArrayList<>();
            for (Lesson l : lessons) {
                Map<String, Object> map = new HashMap<>();
                map.put("day", l.getDay());
                map.put("subject", l.getSubject());
                map.put("time", l.getTime());
                map.put("room", l.getRoom());
                map.put("className", l.getClassName());
                map.put("lessonNumber", l.getLessonNumber());
                list.add(map);
            }
            gson.toJson(list, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadLessons() {
        try (FileReader reader = new FileReader(FILE_NAME)) {
            Type type = new TypeToken<List<Map<String, String>>>(){}.getType();
            List<Map<String, String>> data = gson.fromJson(reader, type);
            lessons.clear();
            if (data != null) {
                for (Map<String, String> map : data) {
                    lessons.add(new Lesson(
                            map.get("day"),
                            map.get("subject"),
                            map.get("time"),
                            map.get("room"),
                            map.get("className"),
                            Integer.parseInt(map.get("lessonNumber"))
                    ));
                }
            }
        } catch (Exception e) {
            lessons.clear();
        }
    }

    private void saveDuties() {
        try (FileWriter writer = new FileWriter(DUTY_FILE_NAME)) {
            List<Map<String, String>> list = new ArrayList<>();
            for (Duty d : duties) {
                Map<String, String> map = new HashMap<>();
                map.put("day", d.getDay());
                map.put("start", d.getStart().toString());
                map.put("end", d.getEnd().toString());
                map.put("floor", d.getFloor());
                list.add(map);
            }
            gson.toJson(list, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadDuties() {
        try (FileReader reader = new FileReader(DUTY_FILE_NAME)) {
            Type type = new TypeToken<List<Map<String, String>>>(){}.getType();
            List<Map<String, String>> data = gson.fromJson(reader, type);
            duties.clear();
            if (data != null) {
                for (Map<String, String> map : data) {
                    duties.add(new Duty(
                            map.get("day"),
                            LocalTime.parse(map.get("start")),
                            LocalTime.parse(map.get("end")),
                            map.get("floor")
                    ));
                }
            }
        } catch (Exception e) {
            duties.clear();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}