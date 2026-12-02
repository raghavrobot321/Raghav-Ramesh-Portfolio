package com.habitapp;

// Raghav Ramesh
// Calendar for Improvement App

// Java FX
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// Time
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

import javax.swing.text.html.ListView;

public class Calendar extends Application
{
    // Set the current year and month to the present date
    private YearMonth currentYearMonth = YearMonth.now();
    private LocalDate selectedDate = LocalDate.now();
    
    // Stores tasks and habits mapped to specific dates
    private final Map<LocalDate, List<String>> taskDatabase = new HashMap<>();

    private GridPane calendarGrid;
    private Label monthYearTitle;
    private ListView<String> taskListView;
    private TextField taskInputField;

    @Override
    public void start(Stage primaryStage)
    {
        primaryStage.setTitle("Self-Improvement Habit Tracker");

        // Main BorderPane layout with clean padding and soft background
        BorderPane rootLayout = new BorderPane();
        rootLayout.setPadding(new Insets(15));
        rootLayout.setStyle("-fx-background-color: #f4f6f9;");

        // --- TOP: TITLE & MONTH NAVIGATION BAR ---
        VBox topContainer = new VBox(10);
        topContainer.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("My Habit & Wellness Tracker");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox navBar = new HBox(15);
        navBar.setAlignment(Pos.CENTER);

        Button prevButton = new Button("❮ Prev");
        monthYearTitle = new Label();
        monthYearTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #34495e;");
        Button nextButton = new Button("Next ❯");

        styleButton(prevButton);
        styleButton(nextButton);

        prevButton.setOnAction(e -> {
            currentYearMonth = currentYearMonth.minusMonths(1);
            updateCalendarGrid();
        });

        nextButton.setOnAction(e -> {
            currentYearMonth = currentYearMonth.plusMonths(1);
            updateCalendarGrid();
        });

        navBar.getChildren().addAll(prevButton, monthYearTitle, nextButton);
        topContainer.getChildren().addAll(titleLabel, navBar);
        rootLayout.setTop(topContainer);

        // --- LEFT: SIDEBAR (HABITS & CUSTOM TASKS) ---
        VBox sidebar = new VBox(12);
        sidebar.setPrefWidth(250);
        sidebar.setStyle("-fx-background-color: #ffffff; -fx-padding: 15px; -fx-background-radius: 8; -fx-border-color: #dcdde1; -fx-border-radius: 8;");
        
        Label sidebarHeader = new Label("Daily Habits:");
        sidebarHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #34495e;");

        // Your original default habit buttons
        Button waterBtn = new Button("Drink Water!");
        Button meditateBtn = new Button("Meditate 10 mins.");
        Button readBtn = new Button("Read 5 pages of your favorite book!");
        
        styleHabitButton(waterBtn);
        styleHabitButton(meditateBtn);
        styleHabitButton(readBtn);

        waterBtn.setOnAction(e -> addDefaultTask("Drink Water!"));
        meditateBtn.setOnAction(e -> addDefaultTask("Meditate 10 mins."));
        readBtn.setOnAction(e -> addDefaultTask("Read 5 pages of your favorite book!"));

        Separator separator = new Separator();

        // Custom task section
        Label customLabel = new Label("Add Custom Task:");
        customLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
        
        taskInputField = new TextField();
        taskInputField.setPromptText("Type custom task...");
        
        Button addTaskButton = new Button("Add to Selected Date");
        styleButton(addTaskButton);
        addTaskButton.setMaxWidth(Double.MAX_VALUE);

        addTaskButton.setOnAction(e -> {
            String text = taskInputField.getText().trim();
            if (!text.isEmpty()) 
            {
                taskDatabase.computeIfAbsent(selectedDate, k -> new ArrayList<>()).add(text);
                taskInputField.clear();
                refreshTaskList();
                updateCalendarGrid(); // Refresh to show task indicator dot
            }
        });

        Label listHeader = new Label("Tasks for Selected Date:");
        listHeader.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

        taskListView = new ListView<>();
        taskListView.setStyle("-fx-background-radius: 6; -fx-border-color: #dfe4ea; -fx-border-radius: 6;");

        sidebar.getChildren().addAll(
                sidebarHeader, 
                waterBtn, 
                meditateBtn, 
                readBtn, 
                separator, 
                customLabel, 
                taskInputField, 
                addTaskButton, 
                listHeader, 
                taskListView
        );
        rootLayout.setLeft(sidebar);
        BorderPane.setMargin(sidebar, new Insets(15, 15, 0, 0));

        // --- CENTER: CALENDAR GRID ---
        calendarGrid = new GridPane();
        calendarGrid.setHgap(6);
        calendarGrid.setVgap(6);
        calendarGrid.setAlignment(Pos.CENTER);
        updateCalendarGrid();

        StackPane calendarContainer = new StackPane(calendarGrid);
        calendarContainer.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 8; -fx-border-color: #dcdde1; -fx-border-radius: 8;");
        rootLayout.setCenter(calendarContainer);
        BorderPane.setMargin(calendarContainer, new Insets(15, 0, 0, 0));

        // Create the window to be displayed
        Scene scene = new Scene(rootLayout, 920, 560);
        primaryStage.setScene(scene);
        primaryStage.show();

        refreshTaskList();
    }

    private void addDefaultTask(String task) {
        taskDatabase.computeIfAbsent(selectedDate, k -> new ArrayList<>()).add(task);
        refreshTaskList();
        updateCalendarGrid();
    }

    // --- CALENDAR GENERATION LOGIC ---
    private void updateCalendarGrid()
    {
        calendarGrid.getChildren().clear();
        monthYearTitle.setText(currentYearMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + currentYearMonth.getYear());

        // Day of week headers
        String[] daysOfWeek = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (int i = 0; i < 7; i++) {
            Label dayLabel = new Label(daysOfWeek[i]);
            dayLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
            calendarGrid.add(dayLabel, i, 0);
            GridPane.setHalignment(dayLabel, javafx.geometry.HPos.CENTER);
        }

        LocalDate firstOfMonth = currentYearMonth.atDay(1);
        int dayOfWeekValue = firstOfMonth.getDayOfWeek().getValue() % 7; // Sunday = 0
        int daysInMonth = currentYearMonth.lengthOfMonth();

        int row = 1;
        int col = dayOfWeekValue;

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentYearMonth.atDay(day);
            StackPane cell = createDayCell(date);

            calendarGrid.add(cell, col, row);

            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }
    }

    // --- CREATE INDIVIDUAL DAY CELLS ---
    private StackPane createDayCell(LocalDate date) {
        StackPane cell = new StackPane();
        cell.setPrefSize(75, 65);
        
        boolean isSelected = date.equals(selectedDate);
        boolean isToday = date.equals(LocalDate.now());

        String bgColor = "#ffffff";
        if (isSelected) {
            bgColor = "#3498db"; // Highlight selected day in blue
        } else if (isToday) {
            bgColor = "#ecf0f1"; // Highlight today's date in light grey
        }

        cell.setStyle("-fx-background-color: " + bgColor + "; -fx-background-radius: 6; -fx-border-color: #dfe4ea; -fx-border-radius: 6; -fx-cursor: hand;");

        Label dayNumber = new Label(String.valueOf(date.getDayOfMonth()));
        dayNumber.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + (isSelected ? "white;" : "#2c3e50;"));

        // Add a red indicator dot if tasks exist on this date
        if (taskDatabase.containsKey(date) && !taskDatabase.get(date).isEmpty()) {
            Region dot = new Region();
            dot.setMaxSize(5, 5);
            dot.setStyle("-fx-background-color: " + (isSelected ? "white" : "#e74c3c") + "; -fx-background-radius: 3;");
            StackPane.setAlignment(dot, Pos.BOTTOM_CENTER);
            StackPane.setMargin(dot, new Insets(0, 0, 6, 0));
            cell.getChildren().add(dot);
        }

        cell.getChildren().add(dayNumber);

        // Click handler to select date and display its tasks
        cell.setOnMouseClicked(e -> {
            selectedDate = date;
            updateCalendarGrid();
            refreshTaskList();
        });

        return cell;
    }

    private void refreshTaskList() {
        taskListView.getItems().clear();
        List<String> tasks = taskDatabase.get(selectedDate);
        if (tasks != null) {
            taskListView.getItems().addAll(tasks);
        }
    }

    private void styleButton(Button btn) {
        btn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 6 12; -fx-cursor: hand; -fx-font-weight: bold;");
    }

    private void styleHabitButton(Button btn) {
        btn.setStyle("-fx-background-color: #ecf0f1; -fx-text-fill: #2c3e50; -fx-background-radius: 6; -fx-padding: 6 10; -fx-cursor: hand; -fx-alignment: CENTER_LEFT;");
        btn.setMaxWidth(Double.MAX_VALUE);
    }

    // Start GUI
    public static void main(String[] args)
    {
        System.out.println("Launching Calendar Application");
        launch(args);
    }
}