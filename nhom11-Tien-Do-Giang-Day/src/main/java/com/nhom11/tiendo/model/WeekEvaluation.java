package com.nhom11.tiendo.model;
import java.time.LocalDate;
public class WeekEvaluation {
    private final int weekNumber;
    private final String content;
    private final String expectedMaterialCode;
    private final LocalDate dueDate;
    private final String status;
    private final String matchedActivityId;
    private final String matchedActivityInfo;
    private final String reason;
    public WeekEvaluation(int weekNumber, String content, String expectedMaterialCode, LocalDate dueDate,
                          String status, String matchedActivityId, String matchedActivityInfo, String reason) {
        this.weekNumber = weekNumber; this.content = content; this.expectedMaterialCode = expectedMaterialCode;
        this.dueDate = dueDate; this.status = status; this.matchedActivityId = matchedActivityId;
        this.matchedActivityInfo = matchedActivityInfo; this.reason = reason;
    }
    public int getWeekNumber() { return weekNumber; }
    public String getContent() { return content; }
    public String getExpectedMaterialCode() { return expectedMaterialCode; }
    public LocalDate getDueDate() { return dueDate; }
    public String getStatus() { return status; }
    public String getMatchedActivityId() { return matchedActivityId; }
    public String getMatchedActivityInfo() { return matchedActivityInfo; }
    public String getReason() { return reason; }
}
