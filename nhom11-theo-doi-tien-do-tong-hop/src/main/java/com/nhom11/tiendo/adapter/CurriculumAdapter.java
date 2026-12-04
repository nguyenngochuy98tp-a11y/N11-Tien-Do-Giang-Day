package com.nhom11.tiendo.adapter;

import com.nhom11.tiendo.model.PlanWeek;
import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class CurriculumAdapter {
    public List<PlanWeek> fetchFromDatabase(LabDatabaseManager dbManager, String targetClassId) {
        List<PlanWeek> list = new ArrayList<>();
        String sql = "SELECT ma_lop, tuan, noi_dung, ma_hoc_lieu_du_kien, ngay_toi_han FROM teaching_plan WHERE ma_lop = ? ORDER BY tuan ASC";
        try (Connection conn = dbManager.getReadOnlyConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, targetClassId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new PlanWeek(rs.getString("ma_lop"), rs.getInt("tuan"), rs.getString("noi_dung"),
                            rs.getString("ma_hoc_lieu_du_kien"), rs.getDate("ngay_toi_han").toLocalDate()));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi đọc teaching_plan: " + e.getMessage());
        }
        return list;
    }

    public List<PlanWeek> fetchFromCsv(String filePath, String targetClassId) {
        List<PlanWeek> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split(",");
                if (p.length >= 5 && p[0].trim().equals(targetClassId)) {
                    list.add(new PlanWeek(p[0].trim(), Integer.parseInt(p[1].trim()), p[2].trim(), p[3].trim(), LocalDate.parse(p[4].trim())));
                }
            }
        } catch (IOException e) {
            System.err.println("Lỗi đọc CSV kế hoạch: " + e.getMessage());
        }
        return list;
    }
}
