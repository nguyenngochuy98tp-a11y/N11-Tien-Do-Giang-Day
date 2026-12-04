package com.nhom11.tiendo.test;

import com.nhom11.tiendo.adapter.CurriculumAdapter;
import com.nhom11.tiendo.adapter.LabDatabaseManager;
import com.nhom11.tiendo.adapter.VleActivityAdapter;
import com.nhom11.tiendo.model.ClassProgressReport;
import com.nhom11.tiendo.service.ProgressEvaluationService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseMatchingIntegrationTest {

    @Test
    void testConnectDatabaseAndVerifyMaterialCodeMatching() {
        LabDatabaseManager dbManager = new LabDatabaseManager("config.yaml", "db/init_lab_db.sql");
        ProgressEvaluationService service = new ProgressEvaluationService(
                new CurriculumAdapter(),
                new VleActivityAdapter()
        );

        ClassProgressReport report = service.evaluateFromDatabase(
                dbManager, "LHP-LAB-01", LocalDate.of(2026, 11, 1)
        );

        assertEquals(10, report.getWeeks().size());
        assertEquals(4L, report.getStatusCounts().get("dung"));
        assertEquals(2L, report.getStatusCounts().get("cham"));
        assertEquals(2L, report.getStatusCounts().get("thieu_minh_chung"));
        assertEquals(2L, report.getStatusCounts().get("chua_toi_han"));
        assertEquals("chua_dung_tien_do", report.getClassStatus());

        assertEquals(1, report.getUnmatchedActivities().size());
        assertEquals("HL-KHAC-99", report.getUnmatchedActivities().get(0).getMaterialCode());
    }
}
