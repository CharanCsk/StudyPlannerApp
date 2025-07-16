package com.example.studyplanner;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarUtils {

    public static String getMonthYearString(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    public static String getDateString(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    public static String getDisplayDateString(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    public static List<CalendarDay> getCalendarDays(Calendar month, List<Task> tasks) {
        List<CalendarDay> calendarDays = new ArrayList<>();

        // Set calendar to first day of month
        Calendar calendar = (Calendar) month.clone();
        calendar.set(Calendar.DAY_OF_MONTH, 1);

        // Get first day of week for this month
        int firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;

        // Add empty days for previous month
        for (int i = 0; i < firstDayOfWeek; i++) {
            CalendarDay emptyDay = new CalendarDay();
            emptyDay.day = 0;
            emptyDay.isCurrentMonth = false;
            calendarDays.add(emptyDay);
        }

        // Get number of days in current month
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        Calendar today = Calendar.getInstance();

        // Add days of current month
        for (int day = 1; day <= daysInMonth; day++) {
            calendar.set(Calendar.DAY_OF_MONTH, day);

            CalendarDay calendarDay = new CalendarDay();
            calendarDay.day = day;
            calendarDay.isCurrentMonth = true;
            calendarDay.calendar = (Calendar) calendar.clone();

            // Check if this is today
            calendarDay.isToday = isSameDay(calendar, today);

            // Count tasks for this day
            List<Task> tasksForDay = getTasksForDate(tasks, calendar);
            calendarDay.taskCount = tasksForDay.size();

            // Check task types
            for (Task task : tasksForDay) {
                if (isTaskOverdue(task, today)) {
                    calendarDay.hasOverdueTasks = true;
                }
                if (isTaskDueToday(task, calendar)) {
                    calendarDay.hasTodayTasks = true;
                }
            }

            calendarDays.add(calendarDay);
        }

        // Fill remaining cells to complete the grid (42 cells = 6 rows × 7 days)
        while (calendarDays.size() < 42) {
            CalendarDay emptyDay = new CalendarDay();
            emptyDay.day = 0;
            emptyDay.isCurrentMonth = false;
            calendarDays.add(emptyDay);
        }

        return calendarDays;
    }

    public static List<Task> getTasksForDate(List<Task> allTasks, Calendar date) {
        List<Task> tasksForDate = new ArrayList<>();
        String dateString = getDateString(date);

        for (Task task : allTasks) {
            if (task.dueDate != null) {
                // Extract date part from task.dueDate (format: "yyyy-MM-dd HH:mm" or just "yyyy-MM-dd")
                String taskDatePart;
                if (task.dueDate.contains(" ")) {
                    taskDatePart = task.dueDate.split(" ")[0];
                } else {
                    taskDatePart = task.dueDate;
                }

                if (taskDatePart.equals(dateString)) {
                    tasksForDate.add(task);
                }
            }
        }

        return tasksForDate;
    }

    public static boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    public static boolean isTaskOverdue(Task task, Calendar currentDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Calendar taskDueDate = Calendar.getInstance();

            String taskDatePart;
            if (task.dueDate.contains(" ")) {
                taskDatePart = task.dueDate.split(" ")[0];
            } else {
                taskDatePart = task.dueDate;
            }

            taskDueDate.setTime(sdf.parse(taskDatePart));

            // Task is overdue if due date is before current date and not completed
            return taskDueDate.before(currentDate) && !task.isCompleted;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isTaskDueToday(Task task, Calendar today) {
        try {
            String todayString = getDateString(today);
            String taskDatePart;
            if (task.dueDate.contains(" ")) {
                taskDatePart = task.dueDate.split(" ")[0];
            } else {
                taskDatePart = task.dueDate;
            }
            return taskDatePart.equals(todayString) && !task.isCompleted;
        } catch (Exception e) {
            return false;
        }
    }

    public static int getTaskCountForDate(List<Task> tasks, Calendar date) {
        return getTasksForDate(tasks, date).size();
    }

    public static String getTaskSummaryForDate(List<Task> tasks, Calendar date) {
        List<Task> tasksForDate = getTasksForDate(tasks, date);

        if (tasksForDate.isEmpty()) {
            return "No tasks scheduled";
        } else if (tasksForDate.size() == 1) {
            return "1 task: " + tasksForDate.get(0).title;
        } else {
            return tasksForDate.size() + " tasks scheduled";
        }
    }
}