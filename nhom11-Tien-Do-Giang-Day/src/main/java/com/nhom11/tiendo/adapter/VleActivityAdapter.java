package com.nhom11.tiendo.adapter;

import com.nhom11.tiendo.model.ActivityItem;
import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class VleActivityAdapter {
    public List<ActivityItem> fetchFromDatabase(LabDatabaseManager dbManager, String targetClassId) {
        List<ActivityItem> list = new ArrayList<>();
        String sql = "SELECT ma_lop, ma_hoat_dong, loai, ma_hoc_lieu, ngay_mo FROM vle_activity WHERE ma_lop = ? ORDER BY ngay_mo ASC, ma_hoat_dong ASC";
        try (Connection conn = dbManager.getReadOnlyConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, targetClassId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ActivityItem(rs.getString("ma_lop"), rs.getString("ma_hoat_dong"), rs.getString("loai"),
                            rs.getString("ma_hoc_lieu"), rs.getDate("ngay_mo").toLocalDate()));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi đọc vle_activity: " + e.getMessage());
        }
        return list;
    }

    public List<ActivityItem> fetchFromCsv(String filePath, String targetClassId) {
        List<ActivityItem> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split(",");
                if (p.length >= 5 && p[0].trim().equals(targetClassId)) {
                    list.add(new ActivityItem(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(), LocalDate.parse(p[4].trim())));
                }
            }
        } catch (IOException e) {
            System.err.println("Lỗi đọc CSV VLE: " + e.getMessage());
        }
        return list;
    }
}
