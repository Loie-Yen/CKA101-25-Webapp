<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@ page import="java.util.*"%>
<%@ page import="memberReport.model.*"%>

<%
    // 💡 實例化 DAO，直接拉出全資料庫的資料
    MemberReportJDBCDAO dao = new MemberReportJDBCDAO();
    List<MemberReportVO> list = dao.getAll();
    pageContext.setAttribute("list", list);
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Webond 後台管理：所有檢舉案總表</title>
<style>
    body {
        font-family: Arial, sans-serif;
        background-color: #f4f6f9;
        margin: 20px;
    }
    table#table-1 {
        width: 100%;
        background-color: #CCCCFF;
        margin-bottom: 20px;
        border: 3px ridge Gray;
        height: 60px;
        text-align: center;
    }
    .report-table {
        width: 100%;
        border-collapse: collapse;
        background-color: white;
        box-shadow: 0px 0px 10px rgba(0,0,0,0.1);
    }
    .report-table th {
        background-color: #4D4DFF;
        color: white;
        padding: 10px;
        font-size: 14px;
        border: 1px solid #ccc;
    }
    .report-table td {
        padding: 8px;
        border: 1px solid #eee;
        font-size: 13px;
        text-align: center;
    }
    .report-table tr:nth-child(even) {
        background-color: #f9f9f9;
    }
    .report-table tr:hover {
        background-color: #f1f1f1;
    }
    .status-badge {
        padding: 2px 6px;
        border-radius: 3px;
        color: white;
        font-size: 11px;
        font-weight: bold;
    }
    .btn-action {
        padding: 4px 10px;
        border: none;
        cursor: pointer;
        border-radius: 3px;
        font-size: 12px;
        color: white;
    }
    .btn-update { background-color: #28a745; }
    .btn-update:hover { background-color: #218838; }
    .btn-delete { background-color: #dc3545; }
    .btn-delete:hover { background-color: #c82333; }
    
    .back-home {
        display: inline-block;
        margin-bottom: 15px;
        font-weight: bold;
        color: blue;
        text-decoration: none;
    }
</style>
</head>
<body>

<table id="table-1">
   <tr><td><h3>Webond 檢舉管理系統</h3><h4>( 檢舉案主總表 —— [R/U/D] 控制中心 )</h4></td></tr>
</table>

<a class="back-home" href="${pageContext.request.contextPath}/memberreport/select_page.jsp">← 返回後台功能首頁</a>

<table class="report-table">
    <thead>
        <tr>
            <th>案號</th>
            <th>檢舉人</th>
            <th>被檢舉人</th>
            <th>類別</th>
            <th>檢舉描述</th>
            <th>建立時間</th>
            <th>狀態</th>
            <th>審核人</th>
            <th>處理備註</th>
            <th>扣點</th>
            <th>審核</th>
            <th>刪除</th>
        </tr>
    </thead>
    <tbody>
        <c:forEach var="reportVO" items="${list}">
            <tr>
                <td><b>${reportVO.reportId}</b></td>
                <td>${reportVO.reporterId}</td>
                <td>${reportVO.reportedId}</td>
                <td>
                    <c:choose>
                        <c:when test="${reportVO.reportCategory == 0}">騷擾</c:when>
                        <c:when test="${reportVO.reportCategory == 1}">不實</c:when>
                        <c:when test="${reportVO.reportCategory == 2}">私下交易</c:when>
                        <c:when test="${reportVO.reportCategory == 3}">其他</c:when>
                        <c:otherwise>未知</c:otherwise>
                    </c:choose>
                </td>
                <%-- 💡 避免描述字數太長撐破表格，限制最多顯示 15 個字 --%>
                <td style="text-align: left; max-width: 150px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" title="${reportVO.reportContent}">
                    ${reportVO.reportContent}
                </td>
                <td><fmt:formatDate value="${reportVO.createdAt}" pattern="yyyy-MM-dd HH:mm"/></td>
                <td>
                    <c:choose>
                        <c:when test="${reportVO.reportStatus == 0}">
                            <span class="status-badge" style="background-color: #ffa500;">待處理</span>
                        </c:when>
                        <c:when test="${reportVO.reportStatus == 2}">
                            <span class="status-badge" style="background-color: #28a745;">成立</span>
                        </c:when>
                        <c:when test="${reportVO.reportStatus == 3}">
                            <span class="status-badge" style="background-color: #dc3545;">不成立</span>
                        </c:when>
                        <c:otherwise><span class="status-badge" style="background-color: #6c757d;">未知</span></c:otherwise>
                    </c:choose>
                </td>
                <td>${reportVO.employeeId == null || reportVO.employeeId == 0 ? '—' : reportVO.employeeId}</td>
                <td style="max-width: 120px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" title="${reportVO.adminNote}">
                    ${reportVO.adminNote == null || reportVO.adminNote == '' ? '—' : reportVO.adminNote}
                </td>
                <td><span style="color:red; font-weight:bold;">${reportVO.violationPoints}</span></td>
                
                <td>
                    <FORM METHOD="post" ACTION="${pageContext.request.contextPath}/memberreport/memberreport.do" style="margin:0;">
                        <input type="hidden" name="reportId" value="${reportVO.reportId}">
                        <input type="hidden" name="action" value="getOne_For_Update">
                        <input type="submit" class="btn-action btn-update" value="審核">
                    </FORM>
                </td>
                
                <td>
                    <FORM METHOD="post" ACTION="${pageContext.request.contextPath}/memberreport/memberreport.do" style="margin:0;" onsubmit="return confirm('確定要永久刪除案號 ${reportVO.reportId} 的檢舉紀錄嗎？');">
                        <input type="hidden" name="reportId" value="${reportVO.reportId}">
                        <input type="hidden" name="action" value="delete">
                        <input type="submit" class="btn-action btn-delete" value="刪除">
                    </FORM>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>

</body>
</html>