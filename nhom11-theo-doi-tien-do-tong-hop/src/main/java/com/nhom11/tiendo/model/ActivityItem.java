package com.nhom11.tiendo.model;
import java.time.LocalDate;
public class ActivityItem {
    private final String classId;
    private final String activityId;
    private final String type;
    private final String materialCode;
    private final LocalDate openedAt;
    public ActivityItem(String classId, String activityId, String type, String materialCode, LocalDate openedAt) {
        this.classId = classId; this.activityId = activityId; this.type = type;
        this.materialCode = materialCode; this.openedAt = openedAt;
    }
    public String getClassId() { return classId; }
    public String getActivityId() { return activityId; }
    public String getType() { return type; }
    public String getMaterialCode() { return materialCode; }
    public LocalDate getOpenedAt() { return openedAt; }
}
