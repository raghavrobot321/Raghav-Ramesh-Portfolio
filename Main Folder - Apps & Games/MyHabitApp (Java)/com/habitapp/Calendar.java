// Raghav Ramesh
// Calendar App as a tool for managing habits and tasks. Built with Java Swing for a desktop application experience.

package com.habitapp;

// Imports
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Connect Calendar to JFrame
public class Calendar extends JFrame 
{
    // Theme Colors Setting
    private Color bgDark;
    private Color panelBg;
    private Color accent;
    private Color todayBg;
    private Color selectedBg;
    private Color textLight;
    private Color textDark;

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

    private static final Theme[] THEMES = {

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
            new Color(16, 36, 27))
    };

    // Create variables for theme colors
    private int currentThemeIndex = 0;
    private JButton themeButton;

    // Set Time and Date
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
    private final Map<LocalDate, List<TaskItem>> tasksByDate = new HashMap<>();

    // Constructor to set up the calendar app
    public Calendar() 
    {
        // Set time and date
        currentMonth = YearMonth.now();
        selectedDate = LocalDate.now();

        // Set up the main window
        setTitle("Habit & Task Calendar");
        setSize(900, 600);

        // Optimization for window to close and center on screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set layout and color
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(15, 15));

        // Add padding around the whole window for a clean look
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(15, 15, 15, 15));

        // Add panels
        add(createCalendarPanel(), BorderLayout.CENTER);
        add(createTaskPanel(), BorderLayout.EAST);

        // Start-up refresh
        refreshCalendar();
        refreshTaskList();
    }

    private JPanel createCalendarPanel() 
    {
        // Main container for the calendar
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBackground(PANEL_BG);
        container.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Navigation Bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL_BG);

        // Month navigation buttons
        JButton previousButton = createStyledButton("<");
        previousButton.addActionListener(e -> 
        {
            currentMonth = currentMonth.minusMonths(1);
            refreshCalendar();
        });

        // Next month button
        JButton nextButton = createStyledButton(">");
        nextButton.addActionListener(e -> 
        {
            currentMonth = currentMonth.plusMonths(1);
            refreshCalendar();
        });

        // Month Label
        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        monthLabel.setForeground(TEXT_LIGHT);

        // Add buttons and label to header
        header.add(previousButton, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(nextButton, BorderLayout.EAST);

        // Grid for Days of Week + Dates
        calendarGrid = new JPanel(new GridLayout(0, 7, 6, 6));
        calendarGrid.setBackground(PANEL_BG);

        // Add header and grid to the main container
        container.add(header, BorderLayout.NORTH);
        container.add(calendarGrid, BorderLayout.CENTER);
        return container;
    }

    // Make task Panel on the right side
    private JPanel createTaskPanel() 
    {
        // Main panel for tasks
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBackground(PANEL_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Selected date shown at top
        selectedDateLabel = new JLabel("", SwingConstants.LEFT);
        selectedDateLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        selectedDateLabel.setForeground(ACCENT);

        // Task list section in middle
        taskListPanel = new JPanel();
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));
        taskListPanel.setBackground(PANEL_BG);

        // Scroll ability for task list
        JScrollPane scrollPane = new JScrollPane(taskListPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(PANEL_BG);

        // Input area at the bottom
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBackground(PANEL_BG);

        taskInput = new JTextField();
        taskInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        taskInput.addActionListener(e -> addTask());

        // Button for adding tasks
        JButton addButton = createStyledButton("Add");
        addButton.addActionListener(e -> addTask());

        // Set addButton and taskInput position
        inputPanel.add(taskInput, BorderLayout.CENTER);
        inputPanel.add(addButton, BorderLayout.EAST);

        // Add all components to the task panel
        panel.add(selectedDateLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(inputPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshCalendar() 
    {
        calendarGrid.removeAll();

        // Update month label
        String monthName = currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault());
        monthLabel.setText(monthName + " " + currentMonth.getYear());

        // Days of the week setup
        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

        // Go through days of the week to make labels and add into grid
        for (String day : days) 
        {
            JLabel label = new JLabel(day, SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(ACCENT);
            calendarGrid.add(label);
        }

        // Make offset for the first day of the month to align correctly in the grid when switching months
        LocalDate firstOfMonth = currentMonth.atDay(1);
        int dayOfWeekOffset = firstOfMonth.getDayOfWeek().getValue() % 7;

        // For loop to fill in calendar grid with empty labels for days before the first of the month
        for (int i = 0; i < dayOfWeekOffset; i++) 
        {
            calendarGrid.add(new JLabel(""));
        }

        // Add buttons for each day of the month
        int daysInMonth = currentMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();

        // Loop through each day of the month and create a button for it
        for (int day = 1; day <= daysInMonth; day++) 
        {
            LocalDate date = currentMonth.atDay(day);
            List<TaskItem> dayTasks = tasksByDate.getOrDefault(date, List.of());

            // Dot indicator for days with tasks
            String label = dayTasks.isEmpty() ? String.valueOf(day) : day + " •";
            JButton dayButton = new JButton(label);

            // Style the day buttons
            dayButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dayButton.setFocusPainted(false);
            dayButton.setBorderPainted(false);
            dayButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Change button color according to when it's today, selected, or includes tasks
            if (date.equals(selectedDate)) 
            {
                dayButton.setBackground(SELECTED_BG);
                dayButton.setForeground(TEXT_DARK);
            } 
            else if (date.equals(today)) 
            {
                dayButton.setBackground(TODAY_BG);
                dayButton.setForeground(TEXT_LIGHT);
            } 
            else 
            {
                dayButton.setBackground(BG_DARK);
                dayButton.setForeground(TEXT_LIGHT);
            }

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

    private void refreshTaskList() 
    {
        selectedDateLabel.setText("Tasks: " + selectedDate.toString());
        taskListPanel.removeAll();

        List<TaskItem> tasks = tasksByDate.getOrDefault(selectedDate, new ArrayList<>());

        // Show message for no tasks
        if (tasks.isEmpty()) 
        {
            JLabel emptyLabel = new JLabel("No habits or tasks yet.");
            emptyLabel.setForeground(Color.GRAY);
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            taskListPanel.add(emptyLabel);
        } 
        else 
        {
            // Iterate through tasks for adding UI elements to each
            for (TaskItem task : tasks) 
            {
                // Create row for each task with its own checkbox and delete button
                JPanel row = new JPanel(new BorderLayout());
                row.setBackground(BG_DARK);
                row.setBorder(new EmptyBorder(6, 8, 6, 8));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

                JCheckBox checkBox = new JCheckBox(task.title, task.completed);

                // Style checkbox for theme
                checkBox.setBackground(BG_DARK);
                checkBox.setForeground(task.completed ? Color.GRAY : TEXT_LIGHT);
                checkBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                checkBox.setFocusPainted(false);

                checkBox.addActionListener(e -> {
                    task.completed = checkBox.isSelected();
                    refreshTaskList();
                });

                // Make delete button style for each task
                JButton deleteButton = new JButton("✕");
                deleteButton.setBackground(BG_DARK);
                deleteButton.setForeground(new Color(243, 139, 168));
                deleteButton.setBorderPainted(false);
                deleteButton.setFocusPainted(false);
                deleteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

                // Remove specific task when delete button clicked
                deleteButton.addActionListener(e -> 
                {
                    tasks.remove(task);
                    refreshCalendar();
                    refreshTaskList();
                });

                row.add(checkBox, BorderLayout.CENTER);
                row.add(deleteButton, BorderLayout.EAST);

                taskListPanel.add(row);
                taskListPanel.add(Box.createVerticalStrut(6));
            }
        }

        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    // Refresh calendar when new task added
    private void addTask() 
    {
        String text = taskInput.getText().trim();
        
        if (!text.isEmpty()) 
        {
            tasksByDate.computeIfAbsent(selectedDate, k -> new ArrayList<>()).add(new TaskItem(text));
            taskInput.setText("");
            refreshCalendar();
            refreshTaskList();
        }
    }

    // Make buttons styled for the dark theme
    private JButton createStyledButton(String text) 
    {
        // Create button
        JButton button = new JButton(text);

        // Style attributes
        button.setBackground(ACCENT);
        button.setForeground(TEXT_DARK);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        // Cursor shown when above button
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Each task item with title and completion status
    private static class TaskItem 
    {
        String title;
        boolean completed = false;

        TaskItem(String title) 
        {
            this.title = title;
        }
    }

    // Start up calendar app
    public static void main(String[] args) 
    {
        // Ensure the UI is created on the Event Dispatch Thread for thread safety
        SwingUtilities.invokeLater(() -> 
        {
            Calendar app = new Calendar();
            app.setVisible(true);
        });
    }
}