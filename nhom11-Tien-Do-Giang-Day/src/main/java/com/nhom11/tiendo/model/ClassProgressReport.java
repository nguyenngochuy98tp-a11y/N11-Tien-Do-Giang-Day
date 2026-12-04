package com.nhom11.tiendo.model;
import java.time.LocalDate;
import java.util.*;
public class ClassProgressReport {
    private final String classId;
    private final LocalDate asOfDate;
    private final String dataSourceLabel;
    private final String classStatus;
    private final Map<String, Long> statusCounts;
    private final List<WeekEvaluation> weeks;
    private final List<ActivityItem> unmatchedActivities;
    public ClassProgressReport(String classId, LocalDate asOfDate, String dataSourceLabel, String classStatus,
                               Map<String, Long> statusCounts, List<WeekEvaluation> weeks,
                               List<ActivityItem> unmatchedActivities) {
        this.classId = classId; this.asOfDate = asOfDate; this.dataSourceLabel = dataSourceLabel;
        this.classStatus = classStatus; this.statusCounts = Collections.unmodifiableMap(statusCounts);
        this.weeks = Collections.unmodifiableList(weeks);
        this.unmatchedActivities = Collections.unmodifiableList(unmatchedActivities);
    }
    public String getClassId() { return classId; }
    public LocalDate getAsOfDate() { return asOfDate; }
    public String getDataSourceLabel() { return dataSourceLabel; }
    public String getClassStatus() { return classStatus; }
    public Map<String, Long> getStatusCounts() { return statusCounts; }
    public List<WeekEvaluation> getWeeks() { return weeks; }
    public List<ActivityItem> getUnmatchedActivities() { return unmatchedActivities; }
}
