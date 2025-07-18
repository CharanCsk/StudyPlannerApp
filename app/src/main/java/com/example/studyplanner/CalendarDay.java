package com.example.studyplanner;

import java.util.Calendar;

public class CalendarDay {
    public int day;
    public boolean isCurrentMonth;
    public boolean isToday;
    public boolean isSelected;
    public int taskCount;
    public boolean hasOverdueTasks;
    public boolean hasTodayTasks;
    public Calendar calendar;

    public CalendarDay() {
        this.day = 0;
        this.isCurrentMonth = false;
        this.isToday = false;
        this.isSelected = false;
        this.taskCount = 0;
        this.hasOverdueTasks = false;
        this.hasTodayTasks = false;
        this.calendar = null;
    }
}
