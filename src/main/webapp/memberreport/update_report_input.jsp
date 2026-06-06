<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page import="memberReport.model.*"%>

<%
    // 💡 接收從 Servlet (getOne_For_Update) 轉發過來準備被修改的 VO 物件
    MemberReportVO memberReportVO = (MemberReportVO) request.getAttribute("memberReportVO");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Webond 後台管理：審核案件修改</title>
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
    .error-block {
        color: red;
        background-color: #fee;
        border: 1px solid red;
        padding: 10px;
        width: 580px;
        border-radius: 5px;
        margin-bottom: 15px;
    }
    .update-table {
        width: 600px;
        border-collapse: collapse;
        background-color: white;
        box-shadow: 0px 0px 10px rgba(0,0,0,0.1);
    }
    .update-table th {
        background-color: #4D4DFF;
        color: white;
        padding: 12px;
        font-size: 16px;
    }
    .update-table td {
        padding: 10px;
        border: 1px solid #eee;
        font-size: 14px;
    }
    .update-table td.label {
        background-color: #f9f9f9;
        font-weight: bold;
        width: 160px;
        text-align: right;
    }
    .readonly-text {
        color: #666;
        background-color: #f0f0f0;
        padding: 4px 8px;
        border-radius: 3px;
        display: inline-block;
    }
    .submit-btn {
        background-color: #28a745;
        color: white;
        padding: 8px 20px;
        border: none;
        cursor: pointer;
        font-size: 14px;
        border-radius: 3px;
    }
    .submit-btn:hover { background-color: #218838; }
    
    .back-btn {
        background-color: #6c757d;
        color: white;
        padding: 8px 20px;
        border: none;
        cursor: pointer;
        font-size: 14px;
        border-radius: 3px;
        text-decoration: none;
    }
    .back-btn:hover { background-color: #5a6268; }
</style>
</head>
<body>

<table id="table-1">
   <tr><td><h3>Webond 管理後台</h3><h4>( 案件審核判決面板 )</h4></td></tr>
</table>

<%-- 💡 錯誤表列：如果送出後格式驗證失敗（例如扣點打負數），會顯示錯誤訊息 --%>
<c:if test="${not empty errorMsgs}">
    <div class="error-block">
        <b>請修正以下審核錯誤:</b>
        <ul>
            <c:forEach var="message" items="${errorMsgs}">
                <li style="color:red">${message}</li>
            </c:forEach>
        </ul>
    </div>
</c:if>

<FORM METHOD="post" ACTION="${pageContext.request.contextPath}/memberreport/memberreport.do" name="form1">
    <table class="update-table">
        <tr>
            <th colspan="2">⚖️ 案號：${memberReportVO.reportId} 審核處置</th>
        </tr>
        
        <tr>
            <td class="label">檢舉案號 (PK):</td>
            <td>
                <span class="readonly-text">${memberReportVO.reportId}</span>
                <input type="hidden" name="reportId" value="${memberReportVO.reportId}">
            </td>
        </tr>
        <tr>
            <td class="label">檢舉人會員編號:</td>
            <td><span class="readonly-text">${memberReportVO.reporterId}</span></td>
        </tr>
        <tr>
            <td class="label">被檢舉人會員編號:</td>
            <td><span class="readonly-text">${memberReportVO.reportedId}</span></td>
        </tr>
        <tr>
            <td class="label">原始檢舉描述:</td>
            <td><div style="color: #555; white-space: pre-wrap;">${memberReportVO.reportContent}</div></td>
        </tr>
        
        <tr>
            <td class="label">⚖️ 判決處置狀態:</td>
            <td>
                <select name="reportStatus">
                    <option value="0" ${memberReportVO.reportStatus == 0 ? 'selected':''}>0: 待處理 (暫緩)</option>
                    <option value="2" ${memberReportVO.reportStatus == 2 ? 'selected':''}>2: 檢舉成立 (懲處)</option>
                    <option value="3" ${memberReportVO.reportStatus == 3 ? 'selected':''}>3: 檢舉不成立 (結案)</option>
                </select>
            </td>
        </tr>
        <tr>
            <td class="label">👮 審核管理員編號:</td>
            <td>
                <input type="text" name="employeeId" value="${memberReportVO.employeeId == 0 ? '7001' : memberReportVO.employeeId}" style="width: 100px;">
            </td>
        </tr>
        <tr>
            <td class="label">📝 管理員判決備註:</td>
            <td>
                <textarea name="adminNote" rows="4" cols="45" placeholder="請輸入對此案件的審核原因或判決依據...">${memberReportVO.adminNote}</textarea>
            </td>
        </tr>
        <tr>
            <td class="label">❌ 判定違規扣點:</td>
            <td>
                <input type="text" name="violationPoints" value="${memberReportVO.violationPoints}" style="width: 60px; text-align: center;"> 點
            </td>
        </tr>
    </table>
    
    <br>
    <input type="hidden" name="action" value="update">
    
    <div style="display: flex; gap: 15px;">
        <input type="submit" class="submit-btn" value="送出審核判決">
        <a href="listAllReport.jsp" class="back-btn">取消並返回總表</a>
    </div>
</FORM>

</body>
</html>