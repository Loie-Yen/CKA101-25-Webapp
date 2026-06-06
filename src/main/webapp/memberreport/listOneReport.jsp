<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@ page import="memberReport.model.*"%>

<%
    // 雖然是用 EL 拿資料，但保留傳統 Java 轉型檢查，確保是 Servlet 查完帶過來的
    MemberReportVO memberReportVO = (MemberReportVO) request.getAttribute("memberReportVO");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>後台管理：單筆檢舉案詳細資料</title>
<style>
    body {
        font-family: Arial, sans-serif;
        background-color: #f4f6f9;
        margin: 20px;
    }
    table#table-1 {
        width: 600px;
        background-color: #CCCCFF;
        margin-bottom: 20px;
        border: 3px ridge Gray;
        height: 60px;
        text-align: center;
    }
    .detail-table {
        width: 600px;
        border-collapse: collapse;
        background-color: white;
        border: 1px solid #ccc;
        box-shadow: 0px 0px 10px rgba(0,0,0,0.1);
    }
    .detail-table th {
        background-color: #4D4DFF;
        color: white;
        padding: 12px;
        font-size: 16px;
    }
    .detail-table td {
        padding: 10px;
        border: 1px solid #eee;
        font-size: 14px;
    }
    .detail-table td.label {
        background-color: #f9f9f9;
        font-weight: bold;
        width: 150px;
        text-align: right;
    }
    .evidence-img {
        max-width: 300px;
        max-height: 300px;
        border: 1px solid #ddd;
        padding: 5px;
        background: #fff;
    }
    .status-badge {
        padding: 3px 8px;
        border-radius: 3px;
        color: white;
        font-size: 12px;
        font-weight: bold;
    }
    .back-link {
        display: inline-block;
        margin-top: 15px;
        font-weight: bold;
        color: blue;
        text-decoration: none;
    }
    .back-link:hover {
        text-decoration: underline;
    }
</style>
</head>
<body>

<table id="table-1">
   <tr><td><h3>Webond 管理後台</h3><h4>( 單筆檢舉案詳細內容 )</h4></td></tr>
</table>

<table class="detail-table">
    <tr>
        <th colspan="2">案件編號：${memberReportVO.reportId} 的完整資訊</th>
    </tr>
    <tr>
        <td class="label">檢舉案號 (PK):</td>
        <td>${memberReportVO.reportId}</td>
    </tr>
    <tr>
        <td class="label">檢舉人會員編號:</td>
        <td>${memberReportVO.reporterId}</td>
    </tr>
    <tr>
        <td class="label">被檢舉人會員編號:</td>
        <td>${memberReportVO.reportedId}</td>
    </tr>
    <tr>
        <td class="label">檢舉類別:</td>
        <td>
            <c:choose>
                <c:when test="${memberReportVO.reportCategory == 0}">0: 騷擾行為</c:when>
                <c:when test="${memberReportVO.reportCategory == 1}">1: 內容不實</c:when>
                <c:when test="${memberReportVO.reportCategory == 2}">2: 私下交易</c:when>
                <c:when test="${memberReportVO.reportCategory == 3}">3: 其他原因</c:when>
                <c:otherwise>未知類別</c:otherwise>
            </c:choose>
        </td>
    </tr>
    <tr>
        <td class="label">檢舉詳細描述:</td>
        <td><div style="white-space: pre-wrap;">${memberReportVO.reportContent}</div></td>
    </tr>
    <tr>
        <td class="label">證據截圖:</td>
        <td>
            <c:choose>
                <c:when test="${not empty memberReportVO.evidencePath}">
                    <%-- 💡 自動串接專案根路徑，把資料庫存的路徑字串渲染成真實圖片 --%>
                    <img class="evidence-img" src="${pageContext.request.contextPath}${memberReportVO.evidencePath}" alt="證據截圖">
                </c:when>
                <c:otherwise><span style="color:gray;">未提供圖片證據</span></c:otherwise>
            </c:choose>
        </td>
    </tr>
    <tr>
        <td class="label">案件建立時間:</td>
        <td><fmt:formatDate value="${memberReportVO.createdAt}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
    </tr>
    
    <tr>
        <td class="label">目前處理狀態:</td>
        <td>
            <c:choose>
                <c:when test="${memberReportVO.reportStatus == 0}">
                    <span class="status-badge" style="background-color: #ffa500;">0: 待處理</span>
                </c:when>
                <c:when test="${memberReportVO.reportStatus == 2}">
                    <span class="status-badge" style="background-color: #28a745;">2: 檢舉成立</span>
                </c:when>
                <c:when test="${memberReportVO.reportStatus == 3}">
                    <span class="status-badge" style="background-color: #dc3545;">3: 檢舉不成立</span>
                </c:when>
                <c:otherwise><span class="status-badge" style="background-color: #6c757d;">未知狀態</span></c:otherwise>
            </c:choose>
        </td>
    </tr>
    <tr>
        <td class="label">審核管理員編號:</td>
        <td>${memberReportVO.employeeId == null || memberReportVO.employeeId == 0 ? '（尚未指派）' : memberReportVO.employeeId}</td>
    </tr>
    <tr>
        <td class="label">管理員判決備註:</td>
        <td>${memberReportVO.adminNote == null || memberReportVO.adminNote == '' ? '（無備註）' : memberReportVO.adminNote}</td>
    </tr>
    <tr>
        <td class="label">判定違規扣點:</td>
        <td><span style="font-weight:bold; color:red;">${memberReportVO.violationPoints}</span> 點</td>
    </tr>
    <tr>
        <td class="label">審核完成時間:</td>
        <td>
            <c:choose>
                <c:when test="${not empty memberReportVO.processedAt}">
                    <fmt:formatDate value="${memberReportVO.processedAt}" pattern="yyyy-MM-dd HH:mm:ss"/>
                </c:when>
                <c:otherwise><span style="color:gray;">（尚未進行審核）</span></c:otherwise>
            </c:choose>
        </td>
    </tr>
</table>

<%-- 💡 提供超連結，點擊直接返回老師範例風格的控制首頁 --%>
<a class="back-link" href="${pageContext.request.contextPath}/memberreport/select_page.jsp">← 返回後台功能首頁</a>

</body>
</html>