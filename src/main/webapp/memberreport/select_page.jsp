<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page import="memberReport.model.*"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Webond MemberReport: Home</title>

<style>
  table#table-1 {
    width: 500px;
    background-color: #CCCCFF;
    margin-top: 5px;
    margin-bottom: 10px;
    border: 3px ridge Gray;
    height: 80px;
    text-align: center;
  }
  table#table-1 h4 {
    color: red;
    display: block;
    margin-bottom: 1px;
  }
  h4 {
    color: blue;
    display: inline;
  }
  .crud-title {
    color: #28a745;
    font-weight: bold;
  }
</style>

</head>
<body bgcolor='white'>

<table id="table-1">
   <tr><td><h3>Webond MemberReport: Home</h3><h4>( MVC 後台控制中心 )</h4></td></tr>
</table>

<p>This is the Home page for Webond MemberReport: Home</p>

<h3>檢舉案管理快捷區:</h3>
<ul>
  <li>
     <a href='${pageContext.request.contextPath}/memberreport/addReport.jsp'>
        <span class="crud-title">[C] 新增案件</span>
     </a> 模擬會員填寫全新檢舉單
  </li>
  <li>
     <a href='${pageContext.request.contextPath}/memberreport/listAllReport.jsp'>
        <span class="crud-title">[R/U/D] 檢舉案總表</span>
     </a> 查看所有案件、進行管理員審核與刪除
  </li>
</ul>

<hr>

<h3>單筆資料查詢 (Read):</h3>
	
<%-- 💡 錯誤表列：完全對齊老師的錯誤阻擋提示機制 --%>
<c:if test="${not empty errorMsgs}">
	<font style="color:red; font-weight:bold;">請修正以下錯誤:</font>
	<ul>
		<c:forEach var="message" items="${errorMsgs}">
			<li style="color:red">${message}</li>
		</c:forEach>
	</ul>
</c:if>

<ul>
  <%-- 管道 1：輸入檢舉案號查詢（由後端 Servlet 控制器進行格式處理與阻擋） --%>
  <li>
    <FORM METHOD="post" ACTION="${pageContext.request.contextPath}/memberreport/memberreport.do" >
        <b>輸入檢舉案號:</b>
        <input type="text" name="reportId" placeholder="例如: 1">
        <input type="hidden" name="action" value="getOne_For_Display">
        <input type="submit" value="送出"> <h4>(資料格式驗證  by Controller).</h4> 
    </FORM>
  </li>
  
  <%-- 管道 2：輸入檢舉案號查詢（由前端 Java Script 進行即時防錯跳窗） --%>
  <li>
    <FORM METHOD="post" ACTION="${pageContext.request.contextPath}/memberreport/memberreport.do" name="form1">
        <b>輸入檢舉案號:</b>
        <input type="text" name="reportId" placeholder="例如: 1">
        <input type="hidden" name="action" value="getOne_For_Display">
        <input type="button" value="送出" onclick="fun1()"> <h4>(資料格式驗證  by Java Script).</h4> 
    </FORM>
  </li>

  <%-- 管道 3：動態下拉選單（用你做好的 JDBCDAO 撈出資料庫現存所有 PK 案號供選擇） --%>
  <% 
     // 實例化你的 DAO 並塞入 pageContext 物件中
     MemberReportJDBCDAO dao = new MemberReportJDBCDAO(); 
     pageContext.setAttribute("reportDAO", dao); 
  %>
  <li>
     <FORM METHOD="post" ACTION="${pageContext.request.contextPath}/memberreport/memberreport.do" >
       <b>選擇現存檢舉案號:</b>
       <select size="1" name="reportId">
         <c:forEach var="reportVO" items="${reportDAO.all}" > 
          <option value="${reportVO.reportId}">案號: ${reportVO.reportId}</option>
         </c:forEach>   
       </select>
       <input type="hidden" name="action" value="getOne_For_Display">
       <input type="submit" value="送出">
    </FORM>
  </li>
  
  <%-- 管道 4：動態下拉選單（顯示被檢舉人編號，但送出仍是該案 PK） --%>
  <li>
     <FORM METHOD="post" ACTION="${pageContext.request.contextPath}/memberreport/memberreport.do" >
       <b>依被檢舉人篩選案號:</b>
       <select size="1" name="reportId">
         <c:forEach var="reportVO" items="${reportDAO.all}" > 
          <option value="${reportVO.reportId}">被檢舉人ID: ${reportVO.reportedId} (案號: ${reportVO.reportId})</option>
         </c:forEach>   
       </select>
       <input type="hidden" name="action" value="getOne_For_Display">
       <input type="submit" value="送出">
     </FORM>
  </li>
</ul>

<script>    
   function fun1(){
      with(document.form1){
         if (reportId.value.trim() == "") {
             alert("請輸入檢舉案號!");
         } else if (isNaN(reportId.value)) {
             alert("檢舉案號格式不正確，必須是數字!");
         } else if (parseInt(reportId.value) <= 0) {
             alert("請填寫大於 0 的正整數案號!");
         } else {
             submit();
         }
      }
   }
</script>

</body>
</html>