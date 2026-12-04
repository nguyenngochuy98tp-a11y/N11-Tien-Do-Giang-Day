
package com.nhom11.tiendo.adapter;

import com.nhom11.tiendo.config.EvaluationConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;

public class LabDatabaseManager {

    private final EvaluationConfig evaluationConfig;

    private final String dbUrl =
        "jdbc:mysql://localhost:3306/tiendo_giangday"
        + "?useUnicode=true"
        + "&characterEncoding=UTF-8"
        + "&useSSL=false"
        + "&serverTimezone=Asia/Ho_Chi_Minh";

    private final String dbUser = "root";
    private final String dbPassword = "";

    public LabDatabaseManager(String configPath, String initSqlPath) {
        this.evaluationConfig =
            EvaluationConfig.loadFromFile(configPath);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL Driver da san sang!");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "Khong tim thay MySQL Connector!", e
            );
        }
    }

    public Connection getReadOnlyConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(
            dbUrl, dbUser, dbPassword
        );

        System.out.println("Ket noi MySQL thanh cong!");
        return conn;
    }

    public EvaluationConfig getEvaluationConfig() {
        return evaluationConfig;
    }

    public LocalDate getDefaultAsOfDate() {
        return evaluationConfig.getAsOfDate();
    }
}
