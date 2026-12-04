package com.nhom11.tiendo.test;

import com.nhom11.tiendo.adapter.CurriculumAdapter;
import com.nhom11.tiendo.adapter.VleActivityAdapter;
import com.nhom11.tiendo.config.EvaluationConfig;
import com.nhom11.tiendo.model.ActivityItem;
import com.nhom11.tiendo.model.ClassProgressReport;
import com.nhom11.tiendo.model.PlanWeek;
import com.nhom11.tiendo.service.ProgressEvaluationService;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Fr08ConfigDateTest {

    @Test
    void testReadConfiguredDateFromYaml() {
        EvaluationConfig cfg = EvaluationConfig.loadFromFile("config.yaml");
        assertEquals(LocalDate.of(2026, 11, 1), cfg.getAsOfDate());
        assertFalse(cfg.isFallbackToCurrentDate());
    }

    @Test
    void testEvaluateWithConfiguredDateOct1() {
        ProgressEvaluationService service = new ProgressEvaluationService(new CurriculumAdapter(), new VleActivityAdapter());
        List<PlanWeek> weeks = new CurriculumAdapter().fetchFromCsv("data/ctdt_ke_hoach_tuan.csv", "LHP-LAB-01");
        List<ActivityItem> acts = new VleActivityAdapter().fetchFromCsv("data/vle_hoat_dong.csv", "LHP-LAB-01");

        ClassProgressReport report = service.buildReport("LHP-LAB-01", LocalDate.of(2026, 10, 1), "config.yaml", weeks, acts);
        assertEquals(3L, report.getStatusCounts().get("dung"));
        assertEquals(7L, report.getStatusCounts().get("chua_toi_han"));
        assertEquals("dung_tien_do", report.getClassStatus());
    }

    @Test
    void testFallbackWhenBlank() throws Exception {
        Path tmp = Files.createTempFile("fr08_blank_", ".yaml");
        Files.writeString(tmp, "ngay_xet: \"\"\nquy_tac_khop: ma_hoc_lieu\n");
        EvaluationConfig cfg = EvaluationConfig.loadFromFile(tmp.toString());
        assertTrue(cfg.isFallbackToCurrentDate());
        assertEquals(LocalDate.now(), cfg.getAsOfDate());
        Files.deleteIfExists(tmp);
    }
}
