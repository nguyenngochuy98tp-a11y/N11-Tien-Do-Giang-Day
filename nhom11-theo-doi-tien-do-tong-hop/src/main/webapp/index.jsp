
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.nhom11.tiendo.model.ClassProgressReport" %>
<%@ page import="com.nhom11.tiendo.model.WeekEvaluation" %>
<%@ page import="com.nhom11.tiendo.model.ActivityItem" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Collections" %>

<%
    // Nhận dữ liệu từ ProgressDashboardServlet
    ClassProgressReport report =
        (ClassProgressReport) request.getAttribute("report");

    // Nếu chưa có dữ liệu report, chuyển về Servlet
    if (report == null) {
        response.sendRedirect(request.getContextPath() + "/index");
        return;
    }

    // Lấy số liệu thống kê
    Map<String, Long> counts = report.getStatusCounts();

    long dung = counts != null && counts.get("dung") != null
            ? counts.get("dung") : 0L;

    long cham = counts != null && counts.get("cham") != null
            ? counts.get("cham") : 0L;

    long thieu = counts != null && counts.get("thieu_minh_chung") != null
            ? counts.get("thieu_minh_chung") : 0L;

    long chuaToiHan = counts != null && counts.get("chua_toi_han") != null
            ? counts.get("chua_toi_han") : 0L;

    // Lấy danh sách kết quả đánh giá
    List<WeekEvaluation> weeks = report.getWeeks() != null
            ? report.getWeeks() : Collections.<WeekEvaluation>emptyList();

    // Lấy danh sách hoạt động không khớp
    List<ActivityItem> unmatchedActivities =
            report.getUnmatchedActivities() != null
            ? report.getUnmatchedActivities()
            : Collections.<ActivityItem>emptyList();

    // Chuyển trạng thái lớp thành tiếng Việt
    String classStatus = report.getClassStatus();
    String classStatusText;
    String classStatusCss;

    if ("dung_tien_do".equals(classStatus)) {
        classStatusText = "Đúng tiến độ";
        classStatusCss = "st-dung";
    } else if ("chua_co_du_lieu".equals(classStatus)) {
        classStatusText = "Chưa có dữ liệu";
        classStatusCss = "st-chua_toi_han";
    } else {
        classStatusText = "Chưa đúng tiến độ";
        classStatusCss = "st-thieu_minh_chung";
    }
%>

<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Theo dõi tiến độ giảng dạy - Nhóm 11</title>

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            font-family: Arial, sans-serif;
            margin: 0;
            padding: 25px;
            background: #f1f5f9;
            color: #1e293b;
        }

        .container {
            max-width: 1250px;
            margin: auto;
            background: #ffffff;
            padding: 28px;
            border-radius: 12px;
            box-shadow: 0 3px 12px rgba(0, 0, 0, 0.08);
        }

        h1 {
            margin-top: 0;
            margin-bottom: 25px;
            color: #0f172a;
            font-size: 25px;
            text-align: center;
        }

        .subtitle {
            text-align: center;
            color: #64748b;
            margin-top: -15px;
            margin-bottom: 25px;
            font-size: 14px;
        }

        /* Form tìm kiếm */
        .filter-bar {
            display: flex;
            gap: 18px;
            align-items: end;
            margin-bottom: 25px;
            padding: 18px;
            background: #f8fafc;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            flex-wrap: wrap;
        }

        .filter-group {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }

        .filter-group label {
            font-weight: bold;
            font-size: 14px;
        }

        .filter-group input {
            padding: 10px;
            border: 1px solid #cbd5e1;
            border-radius: 5px;
            font-size: 14px;
            min-width: 190px;
        }

        .filter-bar button {
            padding: 11px 18px;
            background: #2563eb;
            color: #ffffff;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            font-weight: bold;
        }

        .filter-bar button:hover {
            background: #1d4ed8;
        }

        /* Các thẻ thống kê */
        .section-title {
            font-size: 19px;
            margin: 25px 0 15px;
            color: #0f172a;
        }

        .summary {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
            gap: 15px;
            margin-bottom: 25px;
        }

        .card {
            padding: 18px;
            border-radius: 8px;
            border: 1px solid #e2e8f0;
            background: #ffffff;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.04);
        }

        .card-title {
            font-size: 14px;
            color: #64748b;
            margin-bottom: 10px;
        }

        .card .num {
            font-size: 27px;
            font-weight: bold;
        }

        .green {
            color: #15803d;
        }

        .orange {
            color: #d97706;
        }

        .red {
            color: #dc2626;
        }

        .gray {
            color: #475569;
        }

        /* Nhãn trạng thái */
        .badge {
            display: inline-block;
            padding: 6px 11px;
            border-radius: 20px;
            font-weight: bold;
            font-size: 12px;
            white-space: nowrap;
        }

        .st-dung {
            background: #dcfce7;
            color: #166534;
        }

        .st-cham {
            background: #fef3c7;
            color: #92400e;
        }

        .st-thieu_minh_chung {
            background: #fee2e2;
            color: #991b1b;
        }

        .st-chua_toi_han {
            background: #e2e8f0;
            color: #475569;
        }

        /* Bảng dữ liệu */
        .table-wrapper {
            width: 100%;
            overflow-x: auto;
        }

        table {
            width: 100%;
            min-width: 950px;
            border-collapse: collapse;
            margin-top: 12px;
            font-size: 14px;
        }

        th, td {
            border: 1px solid #e2e8f0;
            padding: 12px;
            text-align: left;
            vertical-align: middle;
        }

        th {
            background: #1e3a8a;
            color: #ffffff;
            font-weight: bold;
        }

        tbody tr:nth-child(even) {
            background: #f8fafc;
        }

        tbody tr:hover {
            background: #eff6ff;
        }

        /* Thông báo */
        .notice {
            margin-top: 22px;
            padding: 17px;
            background: #fffbeb;
            border: 1px solid #fde68a;
            border-radius: 8px;
            font-size: 14px;
        }

        .notice ul {
            padding-left: 22px;
            margin-bottom: 0;
        }

        .notice li {
            margin-top: 10px;
        }

        .empty-data {
            padding: 25px;
            text-align: center;
            color: #64748b;
            background: #f8fafc;
            border: 1px dashed #cbd5e1;
            border-radius: 8px;
        }

        .footer {
            text-align: center;
            margin-top: 30px;
            padding-top: 15px;
            border-top: 1px solid #e2e8f0;
            color: #94a3b8;
            font-size: 13px;
        }

        @media (max-width: 600px) {
            body {
                padding: 10px;
            }

            .container {
                padding: 16px;
            }

            h1 {
                font-size: 20px;
            }

            .filter-group,
            .filter-group input,
            .filter-bar button {
                width: 100%;
            }
        }
    </style>
</head>

<body>

<div class="container">

    <h1>
        HỆ THỐNG THEO DÕI TIẾN ĐỘ GIẢNG DẠY
    </h1>

    <div class="subtitle">
        Nhóm 11 - Chức năng IF-03
    </div>

    <!-- Form lọc dữ liệu -->
    <form class="filter-bar"
          method="get"
          action="<%= request.getContextPath() %>/index">

        <div class="filter-group">
            <label for="maLop">Mã lớp học phần</label>

            <input type="text"
                   id="maLop"
                   name="maLop"
                   value="<%= report.getClassId() %>"
                   required>
        </div>

        <div class="filter-group">
            <label for="ngayXet">Ngày xét (FR-08)</label>

            <input type="date"
                   id="ngayXet"
                   name="ngayXet"
                   value="<%= report.getAsOfDate() %>">
        </div>

        <button type="submit">
            Đối chiếu tiến độ
        </button>

    </form>

    <!-- Thống kê tổng quan -->
    <h2 class="section-title">
        Thống kê tiến độ lớp học phần
    </h2>

    <div class="summary">

        <div class="card">
            <div class="card-title">
                Trạng thái lớp
            </div>

            <div class="num">
                <span class="badge <%= classStatusCss %>">
                    <%= classStatusText %>
                </span>
            </div>
        </div>

        <div class="card">
            <div class="card-title">
                Đúng tiến độ
            </div>

            <div class="num green">
                <%= dung %>
            </div>
        </div>

        <div class="card">
            <div class="card-title">
                Chậm tiến độ
            </div>

            <div class="num orange">
                <%= cham %>
            </div>
        </div>

        <div class="card">
            <div class="card-title">
                Thiếu minh chứng
            </div>

            <div class="num red">
                <%= thieu %>
            </div>
        </div>

        <div class="card">
            <div class="card-title">
                Chưa tới hạn
            </div>

            <div class="num gray">
                <%= chuaToiHan %>
            </div>
        </div>

    </div>

    <!-- Bảng kết quả -->
    <h2 class="section-title">
        Chi tiết đối chiếu tiến độ giảng dạy
    </h2>

    <% if (weeks.isEmpty()) { %>

        <div class="empty-data">
            Không tìm thấy kế hoạch giảng dạy cho lớp
            <strong><%= report.getClassId() %></strong>.
            Vui lòng kiểm tra lại mã lớp hoặc dữ liệu trong database.
        </div>

    <% } else { %>

        <div class="table-wrapper">

            <table>

                <thead>
                    <tr>
                        <th>Tuần</th>
                        <th>Nội dung kế hoạch (CTĐT)</th>
                        <th>Học liệu kỳ vọng</th>
                        <th>Ngày tới hạn</th>
                        <th>Trạng thái</th>
                        <th>Hoạt động VLE khớp</th>
                        <th>Lý do đối chiếu</th>
                    </tr>
                </thead>

                <tbody>

                <% for (WeekEvaluation w : weeks) { %>

                    <%
                        String weekStatus = w.getStatus();
                        String weekStatusText;
                        String weekStatusCss;

                        if ("dung".equals(weekStatus)) {
                            weekStatusText = "Đúng hạn";
                            weekStatusCss = "st-dung";
                        } else if ("cham".equals(weekStatus)) {
                            weekStatusText = "Chậm";
                            weekStatusCss = "st-cham";
                        } else if ("thieu_minh_chung".equals(weekStatus)) {
                            weekStatusText = "Thiếu minh chứng";
                            weekStatusCss = "st-thieu_minh_chung";
                        } else {
                            weekStatusText = "Chưa tới hạn";
                            weekStatusCss = "st-chua_toi_han";
                        }
                    %>

                    <tr>

                        <td>
                            Tuần <%= w.getWeekNumber() %>
                        </td>

                        <td>
                            <%= w.getContent() %>
                        </td>

                        <td>
                            <strong>
                                <%= w.getExpectedMaterialCode() %>
                            </strong>
                        </td>

                        <td>
                            <%= w.getDueDate() %>
                        </td>

                        <td>
                            <span class="badge <%= weekStatusCss %>">
                                <%= weekStatusText %>
                            </span>
                        </td>

                        <td>
                            <%= w.getMatchedActivityInfo() %>
                        </td>

                        <td>
                            <%= w.getReason() %>
                        </td>

                    </tr>

                <% } %>

                </tbody>

            </table>

        </div>

    <% } %>

    <!-- Hoạt động VLE không khớp -->
    <% if (!unmatchedActivities.isEmpty()) { %>

        <div class="notice">

            <strong>
                Hoạt động trên VLE không khớp mã học liệu kế hoạch
            </strong>

            <p>
                Những hoạt động dưới đây không được sử dụng
                để tính trạng thái tiến độ của tuần.
            </p>

            <ul>

                <% for (ActivityItem a : unmatchedActivities) { %>

                    <li>
                        Mã hoạt động:
                        <strong><%= a.getActivityId() %></strong>

                        | Loại:
                        <%= a.getType() %>

                        | Mã học liệu:
                        <strong><%= a.getMaterialCode() %></strong>

                        | Ngày mở:
                        <%= a.getOpenedAt() %>
                    </li>

                <% } %>

            </ul>

        </div>

    <% } %>

    <div class="footer">
        Hệ thống theo dõi tiến độ giảng dạy - Nhóm 11
    </div>

</div>

</body>
</html>
