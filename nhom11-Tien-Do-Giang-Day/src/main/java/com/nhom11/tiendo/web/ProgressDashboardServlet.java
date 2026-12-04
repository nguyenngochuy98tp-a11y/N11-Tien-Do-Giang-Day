package com.nhom11.tiendo.web;

import com.nhom11.tiendo.adapter.CurriculumAdapter;
import com.nhom11.tiendo.adapter.LabDatabaseManager;
import com.nhom11.tiendo.adapter.VleActivityAdapter;
import com.nhom11.tiendo.config.EvaluationConfig;
import com.nhom11.tiendo.model.ClassProgressReport;
import com.nhom11.tiendo.service.ProgressEvaluationService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

@WebServlet(urlPatterns = {"/index", "/tien-do"})
public class ProgressDashboardServlet extends HttpServlet {

    private LabDatabaseManager dbManager;
    private ProgressEvaluationService evaluationService;

    @Override
    public void init() throws ServletException {
        String rootPath = getServletContext().getRealPath("/");
        String configPath = resolveFilePath(rootPath, "config.yaml");
        String sqlPath = resolveFilePath(rootPath, "db/init_lab_db.sql");

        this.dbManager = new LabDatabaseManager(configPath, sqlPath);
        this.evaluationService = new ProgressEvaluationService(
                new CurriculumAdapter(),
                new VleActivityAdapter()
        );
    }

    private String resolveFilePath(String webappRoot, String relativePath) {
        File direct = new File(relativePath);
        if (direct.exists()) return direct.getAbsolutePath();
        if (webappRoot != null) {
            File insideWebapp = new File(webappRoot, relativePath);
            if (insideWebapp.exists()) return insideWebapp.getAbsolutePath();
            File parentWebapp = new File(webappRoot, "../../" + relativePath);
            if (parentWebapp.exists()) return parentWebapp.getAbsolutePath();
        }
        return relativePath;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String classId = req.getParameter("maLop");
        if (classId == null || classId.isBlank()) {
            classId = "LHP-LAB-01";
        } else {
            classId = classId.trim();
        }

        EvaluationConfig cfg = dbManager.getEvaluationConfig();
        LocalDate asOfDate = cfg.getAsOfDate();
        String ngayXetParam = req.getParameter("ngayXet");
        if (ngayXetParam != null && !ngayXetParam.isBlank()) {
            try {
                asOfDate = LocalDate.parse(ngayXetParam.trim());
            } catch (Exception ignored) {}
        }

        ClassProgressReport report = evaluationService.evaluateFromDatabase(dbManager, classId, asOfDate);
        req.setAttribute("report", report);
        req.setAttribute("evalConfig", cfg);
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }
}
