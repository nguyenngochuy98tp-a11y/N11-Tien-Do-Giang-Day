package com.nhom11.tiendo.service;

import com.nhom11.tiendo.adapter.*;
import com.nhom11.tiendo.model.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ProgressEvaluationService {
    private final CurriculumAdapter curriculumAdapter;
    private final VleActivityAdapter vleActivityAdapter;

    public ProgressEvaluationService(CurriculumAdapter curriculumAdapter, VleActivityAdapter vleActivityAdapter) {
        this.curriculumAdapter = curriculumAdapter;
        this.vleActivityAdapter = vleActivityAdapter;
    }

    public List<ActivityItem> findMatchedActivities(PlanWeek week, List<ActivityItem> activities) {
        String expected = week.getMaterialCode();
        return activities.stream()
                .filter(a -> expected != null && expected.equals(a.getMaterialCode()))
                .sorted(Comparator.comparing(ActivityItem::getOpenedAt).thenComparing(ActivityItem::getActivityId))
                .collect(Collectors.toList());
    }

    public WeekEvaluation evaluateWeek(PlanWeek week, List<ActivityItem> activities, LocalDate asOfDate) {
        if (week.getDueDate().isAfter(asOfDate)) {
            return new WeekEvaluation(week.getWeekNumber(), week.getContent(), week.getMaterialCode(), week.getDueDate(),
                    "chua_toi_han", "", "Chưa tới hạn", "Hạn " + week.getDueDate() + " > ngày xét " + asOfDate);
        }
        List<ActivityItem> matched = findMatchedActivities(week, activities);
        if (matched.isEmpty()) {
            return new WeekEvaluation(week.getWeekNumber(), week.getContent(), week.getMaterialCode(), week.getDueDate(),
                    "thieu_minh_chung", "", "Thiếu minh chứng", "Chưa có hoạt động khớp mã " + week.getMaterialCode());
        }
        ActivityItem earliest = matched.get(0);
        String info = earliest.getActivityId() + " (" + earliest.getOpenedAt() + ")";
        if (!earliest.getOpenedAt().isAfter(week.getDueDate())) {
            return new WeekEvaluation(week.getWeekNumber(), week.getContent(), week.getMaterialCode(), week.getDueDate(),
                    "dung", earliest.getActivityId(), info, "Mở đúng hạn (" + earliest.getOpenedAt() + " <= " + week.getDueDate() + ")");
        }
        return new WeekEvaluation(week.getWeekNumber(), week.getContent(), week.getMaterialCode(), week.getDueDate(),
                "cham", earliest.getActivityId(), info, "Mở muộn hơn hạn (" + earliest.getOpenedAt() + " > " + week.getDueDate() + ")");
    }

    public ClassProgressReport evaluateFromDatabase(LabDatabaseManager dbManager, String classId, LocalDate asOfDate) {
        List<PlanWeek> weeks = curriculumAdapter.fetchFromDatabase(dbManager, classId);
        List<ActivityItem> activities = vleActivityAdapter.fetchFromDatabase(dbManager, classId);
        return buildReport(classId, asOfDate, dbManager.getEvaluationConfig().getSourceNote(), weeks, activities);
    }

    public ClassProgressReport buildReport(String classId, LocalDate asOfDate, String sourceLabel,
                                           List<PlanWeek> weeks, List<ActivityItem> activities) {
        List<WeekEvaluation> evaluations = new ArrayList<>();
        Set<String> plannedCodes = weeks.stream().map(PlanWeek::getMaterialCode).collect(Collectors.toSet());
        for (PlanWeek w : weeks) {
            evaluations.add(evaluateWeek(w, activities, asOfDate));
        }
        List<ActivityItem> unmatched = activities.stream()
                .filter(a -> !plannedCodes.contains(a.getMaterialCode()))
                .collect(Collectors.toList());

        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("dung", evaluations.stream().filter(e -> "dung".equals(e.getStatus())).count());
        counts.put("cham", evaluations.stream().filter(e -> "cham".equals(e.getStatus())).count());
        counts.put("thieu_minh_chung", evaluations.stream().filter(e -> "thieu_minh_chung".equals(e.getStatus())).count());
        counts.put("chua_toi_han", evaluations.stream().filter(e -> "chua_toi_han".equals(e.getStatus())).count());

        String classStatus;

        if (weeks.isEmpty()) {
            classStatus = "chua_co_du_lieu";
        } else if (counts.get("cham") > 0 || counts.get("thieu_minh_chung") > 0) {
            classStatus = "chua_dung_tien_do";
        } else {
            classStatus = "dung_tien_do";
        }
        return new ClassProgressReport(classId, asOfDate, sourceLabel, classStatus, counts, evaluations, unmatched);
    }
}
