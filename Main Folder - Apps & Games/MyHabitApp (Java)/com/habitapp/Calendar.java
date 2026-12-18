// Raghav Ramesh
// Calendar App as a tool for managing habits and tasks. Built with Java Swing for a desktop application experience.

package com.habitapp;

// Swing & UI Imports
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Time/Date Imports
import java.time.LocalDate;
import java.time.YearMonth;

import java.time.format.TextStyle;

// Listing and Data Structure Imports
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Preferences Imports
import java.util.prefs.Preferences;


// Connect Calendar to JFrame
public class Calendar extends JFrame 
{
    // Colors
    private Color bgDark;
    private Color panelBg;
    private Color accent;
    private Color todayBg;
    private Color selectedBg;
    private Color textLight;
    private Color textDark;

    // Colors within Themes
    private record Theme(
        String name,
        Color bgDark,
        Color panelBg,
        Color accent,
        Color todayBg,
        Color selectedBg,
        Color textLight,
        Color textDark
    ) {}

    // Set theme presets
    private static final Theme[] THEMES = 
    {

        // Dark Mode
        new Theme("Dark",
            new Color(30, 30, 46),
            new Color(40, 42, 58),
            new Color(137, 180, 250),
            new Color(88, 91, 112),
            new Color(116, 199, 236),
            new Color(205, 214, 244),
            new Color(30, 30, 46)),

        // Light Mode
        new Theme("Light",
            new Color(239, 241, 245),
            new Color(255, 255, 255),
            new Color(30, 102, 245),
            new Color(204, 208, 218),
            new Color(114, 135, 253),
            new Color(44, 48, 68),
            new Color(255, 255, 255)),

        // Grayscale Mode
        new Theme("Grayscale",
            new Color(34, 34, 34),
            new Color(54, 54, 54),
            new Color(190, 190, 190),
            new Color(95, 95, 95),
            new Color(225, 225, 225),
            new Color(235, 235, 235),
            new Color(25, 25, 25)),

        // Purple Mode
        new Theme("Purple",
            new Color(29, 20, 43),
            new Color(45, 31, 66),
            new Color(186, 130, 255),
            new Color(86, 58, 128),
            new Color(213, 174, 255),
            new Color(238, 226, 255),
            new Color(29, 20, 43)),

        // Blue Mode
        new Theme("Blue",
            new Color(15, 28, 46),
            new Color(24, 45, 74),
            new Color(96, 165, 250),
            new Color(42, 77, 125),
            new Color(147, 197, 253),
            new Color(219, 234, 254),
            new Color(15, 28, 46)),

        // Red Mode
        new Theme("Red",
            new Color(43, 18, 22),
            new Color(66, 27, 33),
            new Color(248, 113, 113),
            new Color(122, 46, 56),
            new Color(252, 165, 165),
            new Color(254, 226, 226),
            new Color(43, 18, 22)),

        // Green Mode
        new Theme("Green",
            new Color(16, 36, 27),
            new Color(25, 56, 42),
            new Color(74, 222, 128),
            new Color(43, 97, 72),
            new Color(134, 239, 172),
            new Color(220, 252, 231),
            new Color(16, 36, 27)),

        // Orange Mode
        new Theme("Orange",
        new Color(45, 24, 12),
        new Color(68, 36, 18),
        new Color(251, 146, 60),
        new Color(120, 62, 24),
        new Color(253, 186, 116),
        new Color(255, 237, 213),
        new Color(45, 24, 12)),
    
        // Pink Mode
        new Theme("Pink",
            new Color(45, 16, 32),
            new Color(68, 25, 49),
            new Color(244, 114, 182),
            new Color(122, 42, 86),
            new Color(249, 168, 212),
            new Color(252, 231, 243),
            new Color(45, 16, 32)),

        // Black Mode
        new Theme("Black",
            new Color(10, 10, 10),
            new Color(20, 20, 20),
            new Color(210, 210, 210),
            new Color(55, 55, 55),
            new Color(240, 240, 240),
            new Color(245, 245, 245),
            new Color(10, 10, 10)),

        // Gold Mode
        new Theme("Gold",
            new Color(42, 34, 12),
            new Color(62, 50, 18),
            new Color(250, 204, 21),
            new Color(115, 92, 28),
            new Color(253, 224, 71),
            new Color(254, 249, 195),
            new Color(42, 34, 12))

    };

    // Preference key for storing the selected theme index
    private static final String PREF_THEME_INDEX = "theme_index";
    private int currentThemeIndex = 0;

    // Load the saved theme index from preferences
    private int loadThemeIndex() 
    {
        Preferences prefs = Preferences.userNodeForPackage(Calendar.class);
        int savedIndex = prefs.getInt(PREF_THEME_INDEX, 0);

        if (savedIndex < 0 || savedIndex >= THEMES.length) 
        {
            return 0;
        }
        return savedIndex;
    }

    // Save the selected theme index to preferences
    private void saveThemeIndex(int index) 
    {
        Preferences prefs = Preferences.userNodeForPackage(Calendar.class);
        prefs.putInt(PREF_THEME_INDEX, index);
    }
    
// Variables
    // Time and Date
    private YearMonth currentMonth;
    private LocalDate selectedDate;

    // Panels
    private JPanel calendarPanel;
    private JPanel headerPanel;
    private JPanel taskPanel;
    private JPanel taskListPanel;
    private JPanel inputPanel;
    private JPanel calendarGrid;

    // Labels and Text
    private JLabel monthLabel;
    private JLabel selectedDateLabel;
    private JScrollPane scrollPane;
    private JTextField taskInput;

    // Buttons
    private JButton prevButton;
    private JButton nextButton;
    private JButton addButton;
    private JButton themeButton;

    // Stores tasks/habits per date
    private final Map <LocalDate, List<TaskItem>> tasksByDate = new HashMap<>();

    // Constructor to set up the calendar app
    public Calendar() 
    {
        // Set up time and date
        currentMonth = YearMonth.now();
        selectedDate = LocalDate.now();

        // JFrame settings
        setTitle("Habit & Task Calendar");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        // Add padding around the whole window
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(15, 15, 15, 15));

        // Add panels within JFrame
        add(createCalendarPanel(), BorderLayout.CENTER);
        add(createTaskPanel(), BorderLayout.EAST);

        // Set up theme
        currentThemeIndex = loadThemeIndex();
        applyTheme(THEMES[currentThemeIndex]);
    }

    private JPanel createCalendarPanel() 
    {
        calendarPanel = new JPanel(new BorderLayout(10, 10));
        calendarPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Navigation Bar
        headerPanel = new JPanel(new BorderLayout(8, 0));

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        navButtons.setOpaque(false);

        prevButton = createStyledButton("<");
        prevButton.addActionListener(e -> 
        {
            currentMonth = currentMonth.minusMonths(1);
            refreshCalendar();
        });

        // Next Button
        nextButton = createStyledButton(">");
        nextButton.addActionListener(e -> 
        {
            currentMonth = currentMonth.plusMonths(1);
            refreshCalendar();
        });

        // Navigation Buttons
        navButtons.add(prevButton);
        navButtons.add(nextButton);

        // Month Label Styling
        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        // Theme Button Setup
        themeButton = createStyledButton("Theme: " + THEMES[currentThemeIndex].name());

        themeButton.addActionListener(e -> 
        {
            currentThemeIndex = (currentThemeIndex + 1) % THEMES.length;
            saveThemeIndex(currentThemeIndex);
            applyTheme(THEMES[currentThemeIndex]);
        });

        // Header Panel Layout
        headerPanel.add(navButtons, BorderLayout.WEST);
        headerPanel.add(monthLabel, BorderLayout.CENTER);
        headerPanel.add(themeButton, BorderLayout.EAST);

        // Grid for Days of Week + Dates
        calendarGrid = new JPanel(new GridLayout(0, 7, 6, 6));

        calendarPanel.add(headerPanel, BorderLayout.NORTH);
        calendarPanel.add(calendarGrid, BorderLayout.CENTER);
        return calendarPanel;
    }

    // Task Panel Creation
    private JPanel createTaskPanel() 
    {
        // Task Panel Setup
        taskPanel = new JPanel(new BorderLayout(10, 10));
        taskPanel.setPreferredSize(new Dimension(300, 0));
        taskPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Selected Date Label Setup
        selectedDateLabel = new JLabel("", SwingConstants.LEFT);
        selectedDateLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        // Task List Panel Setup
        taskListPanel = new JPanel();
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));

        // Scroll Pane Setup for Task List
        scrollPane = new JScrollPane(taskListPanel);
        scrollPane.setBorder(null);

        // Input area at the bottom
        inputPanel = new JPanel(new BorderLayout(5, 5));

        // Task Input Field Setup
        taskInput = new JTextField();
        taskInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        taskInput.addActionListener(e -> addTask());

        // Add Button Setup
        addButton = createStyledButton("Add");
        addButton.addActionListener(e -> addTask());

        // Input Panel Layout
        inputPanel.add(taskInput, BorderLayout.CENTER);
        inputPanel.add(addButton, BorderLayout.EAST);

        // Task Panel Layout
        taskPanel.add(selectedDateLabel, BorderLayout.NORTH);
        taskPanel.add(scrollPane, BorderLayout.CENTER);
        taskPanel.add(inputPanel, BorderLayout.SOUTH);

        return taskPanel;
    }

    // Function to apply selected theme
    private void applyTheme(Theme theme) 
    {
        bgDark = theme.bgDark();
        panelBg = theme.panelBg();
        accent = theme.accent();
        todayBg = theme.todayBg();
        selectedBg = theme.selectedBg();
        textLight = theme.textLight();
        textDark = theme.textDark();

        getContentPane().setBackground(bgDark);
        ((JPanel) getContentPane()).setBackground(bgDark);

        // Make sure panels are not null before applying theme
        if (calendarPanel != null) 
        {
            calendarPanel.setBackground(panelBg);
            headerPanel.setBackground(panelBg);
            calendarGrid.setBackground(panelBg);
            monthLabel.setForeground(textLight);
        }

        if (taskPanel != null) 
        {
            taskPanel.setBackground(panelBg);
            selectedDateLabel.setForeground(accent);
            taskListPanel.setBackground(panelBg);
            scrollPane.getViewport().setBackground(panelBg);
            inputPanel.setBackground(panelBg);
        }

        // Iterate through buttons to apply colors
        for (JButton button : List.of(prevButton, nextButton, addButton, themeButton)) 
        {
            if (button != null) 
            {
                button.setBackground(accent);
                button.setForeground(textDark);
            }
        }

        if (themeButton != null) 
        {
            themeButton.setText("Theme: " + theme.name());
        }

        // Update calendar after setting colors
        refreshCalendar();
        refreshTaskList();
        revalidate();
        repaint();
    }

    // Function to refresh calendar when date or month changes
    private void refreshCalendar() 
    {
        calendarGrid.removeAll();

        // Set month label to current month and year
        String monthName = currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault());
        monthLabel.setText(monthName + " " + currentMonth.getYear());

        // Iterate through days of the week and add labels for each
        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        for (String day : days) 
        {
            JLabel lbl = new JLabel(day, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
            lbl.setForeground(accent);
            calendarGrid.add(lbl);
        }

        // Calculate the offset for the first day of the month
        LocalDate firstOfMonth = currentMonth.atDay(1);
        int dayOfWeekOffset = firstOfMonth.getDayOfWeek().getValue() % 7;

        for (int i = 0; i < dayOfWeekOffset; i++) 
        {
            calendarGrid.add(new JLabel(""));
        }

        int daysInMonth = currentMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();

        // Iterate through each day of the month and create buttons for them
        for (int day = 1; day <= daysInMonth; day++) 
        {
            LocalDate date = currentMonth.atDay(day);
            List<TaskItem> dayTasks = tasksByDate.getOrDefault(date, List.of());

            // Create label and button for each day
            String label = dayTasks.isEmpty() ? String.valueOf(day) : day + " •";
            JButton dayButton = new JButton(label);

            // Styling
            dayButton.setFont(new Font("Segoe UI", Font.BOLD, 17));
            dayButton.setFocusPainted(false);
            dayButton.setBorderPainted(false);
            dayButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Make colors and style for day buttons
            if (date.equals(selectedDate)) 
            {
                dayButton.setBackground(selectedBg);
                dayButton.setForeground(textDark);
            } 
            else if (date.equals(today)) 
            {
                dayButton.setBackground(todayBg);
                dayButton.setForeground(textLight);
            } 
            else 
            {
                dayButton.setBackground(bgDark);
                dayButton.setForeground(textLight);
            }

            // Detect clicks on a day
            dayButton.addActionListener(e -> 
            {
                selectedDate = date;
                refreshCalendar();
                refreshTaskList();
            });

            calendarGrid.add(dayButton);
        }

        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    // Function to refresh the task list when a date is selected or tasks are added/removed
    private void refreshTaskList() 
    {
        selectedDateLabel.setText("Tasks: " + selectedDate.toString());
        taskListPanel.removeAll();

        List<TaskItem> tasks = tasksByDate.getOrDefault(selectedDate, new ArrayList<>());

        if (tasks.isEmpty()) 
        {
            JLabel emptyLbl = new JLabel("No habits or tasks yet.");
            emptyLbl.setForeground(Color.GRAY);
            emptyLbl.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            taskListPanel.add(emptyLbl);
        } 
        else 
        {
            // Iterate through each task and create a row for it
            for (TaskItem task : tasks) 
            {
                // Create a row panel
                JPanel row = new JPanel(new BorderLayout());
                row.setBackground(bgDark);
                row.setBorder(new EmptyBorder(6, 8, 6, 8));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

                // Create checkbox for marking completed tasks
                JCheckBox checkBox = new JCheckBox(task.title, task.completed);
                checkBox.setBackground(bgDark);
                checkBox.setForeground(task.completed ? Color.GRAY : textLight);
                checkBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                checkBox.setFocusPainted(false);

                checkBox.addActionListener(e -> 
                {
                    task.completed = checkBox.isSelected();
                    refreshTaskList();
                });

                // Delete Button Settings

                JButton deleteButton = new JButton("✕");

                // Colors and Style for Delete Button
                deleteButton.setBackground(bgDark);
                deleteButton.setForeground(new Color(243, 139, 168));
                deleteButton.setBorderPainted(false);
                deleteButton.setFocusPainted(false);
                deleteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

                // Detect click
                deleteButton.addActionListener(e -> 
                {
                    tasks.remove(task);
                    refreshCalendar();
                    refreshTaskList();
                });

                // Add checkbox and delete button to the row
                row.add(checkBox, BorderLayout.CENTER);
                row.add(deleteButton, BorderLayout.EAST);

                // Add the row to the task list panel
                taskListPanel.add(row);
                taskListPanel.add(Box.createVerticalStrut(6));
            }
        }

        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    // Function to add a new task within a date
    private void addTask() 
    {
        String text = taskInput.getText().trim();
        if (!text.isEmpty()) {
            tasksByDate.computeIfAbsent(selectedDate, k -> new ArrayList<>()).add(new TaskItem(text));
            taskInput.setText("");
            refreshCalendar();
            refreshTaskList();
        }
    }

    // Function for creating styled buttons
    private JButton createStyledButton(String text) 
    {
        JButton button = new JButton(text);
        button.setBackground(accent);
        button.setForeground(textDark);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // Constructor for Task
    private static class TaskItem 
    {
        String title;
        boolean completed = false;

        TaskItem(String title) 
        {
            this.title = title;
        }
    }

    // Start app
    public static void main(String[] args) 
    {
        SwingUtilities.invokeLater(() -> 
        {
            Calendar app = new Calendar();
            app.setVisible(true);
        });
    }
}