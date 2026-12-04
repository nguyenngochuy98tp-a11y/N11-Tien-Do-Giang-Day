package com.nhom11.tiendo.config;

import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.Map;

public class EvaluationConfig {

    private final LocalDate asOfDate;
    private final boolean fallbackToCurrentDate;
    private final String matchingRule;
    private final String sourceNote;

    public EvaluationConfig(LocalDate asOfDate, boolean fallbackToCurrentDate, String matchingRule, String sourceNote) {
        this.asOfDate = asOfDate;
        this.fallbackToCurrentDate = fallbackToCurrentDate;
        this.matchingRule = matchingRule;
        this.sourceNote = sourceNote;
    }

    @SuppressWarnings("unchecked")
    public static EvaluationConfig loadFromFile(String configFilePath) {
        LocalDate now = LocalDate.now();
        String defaultRule = "ma_hoc_lieu";

        if (configFilePath == null || configFilePath.isBlank()) {
            return new EvaluationConfig(now, true, defaultRule, "Không có cấu hình -> dùng ngày hiện tại");
        }

        File file = new File(configFilePath);
        if (!file.exists() || !file.isFile()) {
            return new EvaluationConfig(now, true, defaultRule, "Thiếu file cấu hình -> dùng ngày hiện tại");
        }

        try (InputStream in = new FileInputStream(file)) {
            Yaml yaml = new Yaml();
            Object obj = yaml.load(in);
            if (!(obj instanceof Map)) {
                return new EvaluationConfig(now, true, defaultRule, "File cấu hình trống -> dùng ngày hiện tại");
            }
            Map<String, Object> map = (Map<String, Object>) obj;
            String rule = map.get("quy_tac_khop") != null && !map.get("quy_tac_khop").toString().isBlank()
                    ? map.get("quy_tac_khop").toString().trim()
                    : defaultRule;

            Object rawDate = map.get("ngay_xet");
            if (rawDate == null || rawDate.toString().isBlank()) {
                return new EvaluationConfig(now, true, rule, "ngay_xet trống -> dùng ngày hiện tại");
            }

            LocalDate parsed = LocalDate.parse(rawDate.toString().trim());
            return new EvaluationConfig(parsed, false, rule, "Đọc từ " + file.getPath());
        } catch (Exception e) {
            return new EvaluationConfig(now, true, defaultRule, "Lỗi đọc cấu hình -> dùng ngày hiện tại");
        }
    }

    public LocalDate getAsOfDate() { return asOfDate; }
    public boolean isFallbackToCurrentDate() { return fallbackToCurrentDate; }
    public String getMatchingRule() { return matchingRule; }
    public String getSourceNote() { return sourceNote; }
}
