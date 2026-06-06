<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page import="memberReport.model.*"%>

<%
// 如果新增失敗，Servlet 會將原本輸入的資料放回 request，讓畫面可以回填
MemberReportVO memberReportVO = (MemberReportVO) request.getAttribute("memberReportVO");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">

<title>會員前端：送出新檢舉案</title>

<style>
body {
	font-family: Arial, sans-serif;
	background-color: #f9f9f9;
	margin: 20px;
}

table#table-1 {
	width: 500px;
	background-color: #FFCCCC;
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
	width: 480px;
	border-radius: 5px;
	margin-bottom: 15px;
}

.form-table {
	background-color: #fff;
	border-collapse: collapse;
	width: 500px;
	border: 1px solid #ccc;
}

.form-table td {
	padding: 10px;
	border: 1px solid #eee;
}

.form-table td:first-child {
	background-color: #f2f2f2;
	font-weight: bold;
	width: 140px;
}

.submit-btn {
	background-color: #ff4d4d;
	color: white;
	padding: 8px 20px;
	border: none;
	cursor: pointer;
	font-size: 14px;
}

.submit-btn:hover {
	background-color: #cc0000;
}

.back-btn {
	background-color: #6c757d;
	color: white;
	padding: 8px 20px;
	border: none;
	cursor: pointer;
	font-size: 14px;
}

.back-btn:hover {
	background-color: #5a6268;
}
</style>

</head>

<body>

	<table id="table-1">
		<tr>
			<td>
				<h3>Webond 社交平台</h3>
				<h4>( 會員端：送出檢舉 )</h4>
			</td>
		</tr>
	</table>


	<%-- 錯誤訊息會一次顯示在這個區塊 --%>
	<c:if test="${not empty errorMsgs}">
		<div class="error-block">
			<b>請修正以下錯誤：</b>

			<ul>
				<c:forEach var="message" items="${errorMsgs}">
					<li style="color: red;">${message}</li>
				</c:forEach>
			</ul>
		</div>
	</c:if>


	<form method="post"
		action="${pageContext.request.contextPath}/memberreport/memberreport.do"
		enctype="multipart/form-data" novalidate>

		<table class="form-table">

			<tr>
				<td>您的會員編號:</td>

				<td><input type="text" name="reporterId" placeholder="輸入您的會員編號"
					value="${memberReportVO == null ? '' : memberReportVO.reporterId}">
				</td>
			</tr>


			<tr>
				<td>被檢舉者編號:</td>

				<td><input type="text" name="reportedId" placeholder="輸入被檢舉者編號"
					value="${memberReportVO == null ? '' : memberReportVO.reportedId}">
				</td>
			</tr>


			<tr>
				<td>檢舉類別:</td>

				<td><select name="reportCategory">

						<option value="" disabled
							${memberReportVO==
							null || memberReportVO.reportCategory==null ? 'selected' : ''}>
							-- 請選擇檢舉原因 --</option>

						<option value="0"
							${not empty memberReportVO && memberReportVO.reportCategory == 0 ? 'selected' : ''}>
							0: 騷擾行為</option>

						<option value="1"
							${not empty memberReportVO && memberReportVO.reportCategory == 1 ? 'selected' : ''}>
							1: 內容不實</option>

						<option value="2"
							${not empty memberReportVO && memberReportVO.reportCategory == 2 ? 'selected' : ''}>
							2: 私下交易</option>

						<option value="3"
							${not empty memberReportVO && memberReportVO.reportCategory == 3 ? 'selected' : ''}>
							3: 其他原因</option>

				</select></td>
			</tr>


			<tr>
				<td>詳細內容描述:</td>

				<td><textarea name="reportContent" rows="6" cols="40"
						placeholder="請詳細敘述違規事由...">${memberReportVO == null ? '' : memberReportVO.reportContent}</textarea>
				</td>
			</tr>


			<tr>
				<td>上傳證據截圖:</td>

				<td><input type="file" name="evidencePath" accept="image/*">
				</td>
			</tr>

		</table>

		<br> <input type="hidden" name="action" value="insert">

		<div style="display: flex; gap: 15px;">

			<input type="submit" class="submit-btn" value="確認送出檢舉"> <input
				type="button" class="back-btn" value="返回後台首頁"
				onclick="location.href='select_page.jsp';">

		</div>

	</form>

</body>
</html>