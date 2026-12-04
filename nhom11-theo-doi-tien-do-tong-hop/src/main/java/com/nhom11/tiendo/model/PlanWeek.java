package com.nhom11.tiendo.model;
import java.time.LocalDate;
public class PlanWeek {
    private final String classId;
    private final int weekNumber;
    private final String content;
    private final String materialCode;
    private final LocalDate dueDate;
    public PlanWeek(String classId, int weekNumber, String content, String materialCode, LocalDate dueDate) {
        this.classId = classId; this.weekNumber = weekNumber; this.content = content;
        this.materialCode = materialCode; this.dueDate = dueDate;
    }
    public String getClassId() { return classId; }
    public int getWeekNumber() { return weekNumber; }
    public String getContent() { return content; }
    public String getMaterialCode() { return materialCode; }
    public LocalDate getDueDate() { return dueDate; }
}
