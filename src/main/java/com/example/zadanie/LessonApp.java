package com.example.zadanie;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.util.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.kordamp.bootstrapfx.BootstrapFX;

public class LessonApp extends Application {

    private final Label timeLabel = new Label();
    private final Label lessonLabel = new Label();

    private final List<Lesson> lessons = Arrays.asList(
            new Lesson("Lekcja 0", "07:10", "07:55"),
            new Lesson("Lekcja 1", "08:00", "08:45"),
            new Lesson("Lekcja 2", "08:50", "09:35"),
            new Lesson("Lekcja 3", "09:45", "10:30"),
            new Lesson("Lekcja 4", "10:40", "11:25"),
            new Lesson("Lekcja 5", "11:40", "12:25"),
            new Lesson("Lekcja 6", "12:35", "13:20"),
            new Lesson("Lekcja 7", "13:35", "14:20"),
            new Lesson("Lekcja 8", "14:25", "15:10"),
            new Lesson("Lekcja 9", "15:15", "16:00"),
            new Lesson("Lekcja 10", "16:05", "16:50"),
            new Lesson("Lekcja 11", "16:55", "17:40"),
            new Lesson("Lekcja 12", "17:45", "18:30")
    );

    @Override
    public void start(Stage stage) {
        VBox layout = new VBox(15);
        layout.getStyleClass().add("p-4");

        Label title = new Label("🕒 Plan lekcji");
        title.getStyleClass().add("h3");

        timeLabel.getStyleClass().add("h5");
        lessonLabel.getStyleClass().add("lead");

        layout.getChildren().addAll(title, timeLabel, lessonLabel);

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateTime()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

        Scene scene = new Scene(layout, 400, 250);
        scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());

        stage.setTitle("Plan Lekcji");
        stage.setScene(scene);
        stage.show();
    }

    private void updateTime() {
        LocalTime now = LocalTime.now();
        String formattedTime = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        timeLabel.setText("Aktualny czas: " + formattedTime);
        lessonLabel.setText("Teraz: " + getCurrentLesson(now));
    }

    private String getCurrentLesson(LocalTime time) {
        for (Lesson l : lessons) {
            if (!time.isBefore(l.start) && time.isBefore(l.end)) {
                return l.name + " (" + l.start + " - " + l.end + ")";
            }
        }
        return "Brak lekcji (przerwa lub po zajęciach)";
    }

    public static void main(String[] args) {
        launch();
    }

    static class Lesson {
        String name;
        LocalTime start, end;

        Lesson(String name, String start, String end) {
            this.name = name;
            this.start = LocalTime.parse(start);
            this.end = LocalTime.parse(end);
        }
    }
}