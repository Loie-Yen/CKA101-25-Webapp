package memberReport.controller;

import java.io.File;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import memberReport.model.MemberReportService;
import memberReport.model.MemberReportVO;

@WebServlet("/memberreport/memberreport.do")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2, // 2MB
		maxFileSize = 1024 * 1024 * 10, // 10MB
		maxRequestSize = 1024 * 1024 * 50) // 50MB
public class MemberReportServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		doPost(req, res);
	}

	public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

		req.setCharacterEncoding("UTF-8");
		String action = req.getParameter("action");

		// 雇用 Service 大總管來幫忙調度
		MemberReportService reportSvc = new MemberReportService();

		// =========================================================================
		// 【功能 1】來自 select_page.jsp 的請求 —— 單筆查詢某案詳細內容
		// =========================================================================
		if ("getOne_For_Display".equals(action)) {

			List<String> errorMsgs = new LinkedList<String>();
			req.setAttribute("errorMsgs", errorMsgs);

			/*************************** 1.接收請求參數 - 輸入格式的錯誤處理 **********************/
			String str = req.getParameter("reportId");
			if (str == null || (str.trim()).length() == 0) {
				errorMsgs.add("請輸入檢舉案號");
			}

			if (!errorMsgs.isEmpty()) {
				RequestDispatcher failureView = req.getRequestDispatcher("/memberreport/select_page.jsp");
				failureView.forward(req, res);
				return; // 程式中斷
			}

			Integer reportId = null;
			try {
				reportId = Integer.valueOf(str);
			} catch (Exception e) {
				errorMsgs.add("檢舉案號格式不正確，請輸入數字");
			}

			if (!errorMsgs.isEmpty()) {
				RequestDispatcher failureView = req.getRequestDispatcher("/memberreport/select_page.jsp");
				failureView.forward(req, res);
				return; // 程式中斷
			}

			/*************************** 2.開始查詢資料 *****************************************/
			MemberReportVO memberReportVO = reportSvc.getOneMemberReport(reportId);
			if (memberReportVO == null) {
				errorMsgs.add("查無此案號資料");
			}

			if (!errorMsgs.isEmpty()) {
				RequestDispatcher failureView = req.getRequestDispatcher("/memberreport/select_page.jsp");
				failureView.forward(req, res);
				return; // 程式中斷
			}

			/*************************** 3.查詢完成,準備轉交(Send the Success view) *************/
			req.setAttribute("memberReportVO", memberReportVO); // 資料庫取出的 VO 物件，存入 req
			String url = "/memberreport/listOneReport.jsp";
			RequestDispatcher successView = req.getRequestDispatcher(url);
			successView.forward(req, res);
		}

		// =========================================================================
		// 【功能 2】來自 listAllReport.jsp 的請求 —— 點擊「審核」按鈕，撈出舊資料去修改頁面
		// =========================================================================
		if ("getOne_For_Update".equals(action)) {

			List<String> errorMsgs = new LinkedList<String>();
			req.setAttribute("errorMsgs", errorMsgs);

			/*************************** 1.接收請求參數 ****************************************/
			Integer reportId = Integer.valueOf(req.getParameter("reportId"));

			/*************************** 2.開始查詢資料 ****************************************/
			MemberReportVO memberReportVO = reportSvc.getOneMemberReport(reportId);

			/*************************** 3.查詢完成,準備轉交(Send the Success view) ************/
			req.setAttribute("memberReportVO", memberReportVO); // 資料庫取出的 VO 物件，存入 req
			String url = "/memberreport/update_report_input.jsp"; // 轉交到後台審核輸入頁面
			RequestDispatcher successView = req.getRequestDispatcher(url);
			successView.forward(req, res);
		}

		// =========================================================================
		// 【功能 3】來自 update_report_input.jsp 的請求 —— 管理員送出審核結果 (執行 Update)
		// =========================================================================
		if ("update".equals(action)) {

			List<String> errorMsgs = new LinkedList<String>();
			req.setAttribute("errorMsgs", errorMsgs);

			/*************************** 1.接收請求參數 - 輸入格式的錯誤處理 **********************/
			Integer reportId = Integer.valueOf(req.getParameter("reportId").trim());

			Integer employeeId = null;
			try {
				employeeId = Integer.valueOf(req.getParameter("employeeId").trim());
			} catch (NumberFormatException e) {
				errorMsgs.add("員工編號請填寫數字");
			}

			Integer reportStatus = Integer.valueOf(req.getParameter("reportStatus")); // 2:成立, 3:不成立

			String adminNote = req.getParameter("adminNote");
			if (adminNote == null || adminNote.trim().length() == 0) {
				errorMsgs.add("管理員處理備註: 請勿空白");
			}

			Integer violationPoints = null;
			try {
				violationPoints = Integer.valueOf(req.getParameter("violationPoints").trim());
				if (violationPoints < 0) {
					errorMsgs.add("違規扣點不能為負數");
				}
			} catch (NumberFormatException e) {
				violationPoints = 0;
				errorMsgs.add("違規點數請填數字");
			}

			// 💡 為了防止退件時畫面閃退、或唯讀欄位遺失，先利用 reportId 撈出原本完整的 VO
			MemberReportVO memberReportVO = reportSvc.getOneMemberReport(reportId);

			// 將管理員在前端新修改的資料，強行覆蓋進去這隻 VO
			memberReportVO.setReportId(reportId);
			memberReportVO.setEmployeeId(employeeId);
			memberReportVO.setReportStatus(reportStatus);
			memberReportVO.setAdminNote(adminNote);
			memberReportVO.setViolationPoints(violationPoints);

			// 若有格式錯誤，踢回審核輸入頁面
			if (!errorMsgs.isEmpty()) {
				req.setAttribute("memberReportVO", memberReportVO);
				RequestDispatcher failureView = req.getRequestDispatcher("/memberreport/update_report_input.jsp");
				failureView.forward(req, res);
				return; // 程式中斷
			}

			/*************************** 2.開始修改資料 *****************************************/
			memberReportVO = reportSvc.jombackProcessReport(reportId, employeeId, reportStatus, adminNote,
					violationPoints);

			/*************************** 3.修改完成,準備轉交(Send the Success view) *************/
			req.setAttribute("memberReportVO", memberReportVO); // 傳回最新改好的資料物件
			String url = "/memberreport/listAllReport.jsp"; // 審核完成回到後台總表
			RequestDispatcher successView = req.getRequestDispatcher(url);
			successView.forward(req, res);
		}

		// =========================================================================
		// 【功能 4】來自 addReport.jsp 的請求 —— 前台會員送出全新檢舉案
		// =========================================================================
		if ("insert".equals(action)) {

			List<String> errorMsgs = new LinkedList<String>();
			req.setAttribute("errorMsgs", errorMsgs);

			MemberReportVO memberReportVO = new MemberReportVO();

			try {
				/*********************** 1. 接收請求參數與格式驗證 *************************/

				// 檢舉人編號檢查
				Integer reporterId = null;
				String reporterIdStr = req.getParameter("reporterId");

				if (reporterIdStr == null || reporterIdStr.trim().length() == 0) {
					errorMsgs.add("檢舉人編號：請勿空白");
				} else {
					try {
						reporterId = Integer.valueOf(reporterIdStr.trim());
					} catch (NumberFormatException e) {
						errorMsgs.add("檢舉人編號格式錯誤，必須是數字");
					}
				}

				// 被檢舉人編號檢查
				Integer reportedId = null;
				String reportedIdStr = req.getParameter("reportedId");

				if (reportedIdStr == null || reportedIdStr.trim().length() == 0) {
					errorMsgs.add("被檢舉人編號：請勿空白");
				} else {
					try {
						reportedId = Integer.valueOf(reportedIdStr.trim());
					} catch (NumberFormatException e) {
						errorMsgs.add("被檢舉人編號格式錯誤，必須是數字");
					}
				}

				// 檢舉類別檢查
				Integer reportCategory = null;
				String reportCategoryStr = req.getParameter("reportCategory");

				if (reportCategoryStr == null || reportCategoryStr.trim().length() == 0) {
					errorMsgs.add("檢舉類別：請選擇檢舉原因");
				} else {
					try {
						reportCategory = Integer.valueOf(reportCategoryStr.trim());

						if (reportCategory < 0 || reportCategory > 3) {
							errorMsgs.add("檢舉類別格式錯誤");
						}

					} catch (NumberFormatException e) {
						errorMsgs.add("檢舉類別格式錯誤");
					}
				}

				// 檢舉描述檢查
				String reportContent = req.getParameter("reportContent");

				if (reportContent == null || reportContent.trim().length() == 0) {
					errorMsgs.add("詳細內容描述：請勿空白");
				}

				// 圖片檔案檢查
				Part part = req.getPart("evidencePath");
				String evidencePath = null;
				String submittedFileName = null;

				if (part == null || part.getSize() == 0) {
					errorMsgs.add("請上傳證據截圖，以利後台查證。");
				} else {

					submittedFileName = part.getSubmittedFileName();

					if (submittedFileName == null || submittedFileName.trim().length() == 0) {
						errorMsgs.add("請上傳有效的證據截圖。");
					}

					String contentType = part.getContentType();

					if (contentType == null || !contentType.startsWith("image/")) {
						errorMsgs.add("證據檔案必須是圖片格式。");
					}
				}

				// 封裝成臨時 VO，驗證失敗時可以回填
				memberReportVO.setReporterId(reporterId);
				memberReportVO.setReportedId(reportedId);
				memberReportVO.setReportCategory(reportCategory);
				memberReportVO.setReportContent(reportContent);

				// 所有欄位都驗證完後，才一次判斷是否有錯誤
				if (!errorMsgs.isEmpty()) {

					req.setAttribute("memberReportVO", memberReportVO);

					RequestDispatcher failureView =
							req.getRequestDispatcher("/memberreport/addReport.jsp");

					failureView.forward(req, res);
					return;
				}

				/*********************** 2. 驗證成功後才儲存圖片 *************************/

				// 只保留檔名，避免使用者上傳的檔名包含路徑
				submittedFileName = java.nio.file.Paths
						.get(submittedFileName)
						.getFileName()
						.toString();

				String savePath =
						getServletContext().getRealPath("/memberreport/images/memberreport");

				File fileSaveDir = new File(savePath);

				if (!fileSaveDir.exists()) {
					fileSaveDir.mkdirs();
				}

				String fileName = System.currentTimeMillis() + "_" + submittedFileName;

				part.write(savePath + File.separator + fileName);

				evidencePath = "/memberreport/images/memberreport/" + fileName;

				memberReportVO.setEvidencePath(evidencePath);

				/*********************** 3. 開始新增資料 *************************/

				memberReportVO = reportSvc.addMemberReport(
						reporterId,
						reportedId,
						reportCategory,
						reportContent,
						evidencePath
				);

				/*********************** 4. 新增完成，轉交成功頁面 *************************/

				String url = "/memberreport/select_page.jsp";

				RequestDispatcher successView = req.getRequestDispatcher(url);

				successView.forward(req, res);
				return;

			} catch (Exception e) {

				errorMsgs.add("送出檢舉失敗：" + e.getMessage());

				req.setAttribute("memberReportVO", memberReportVO);

				RequestDispatcher failureView =
						req.getRequestDispatcher("/memberreport/addReport.jsp");

				failureView.forward(req, res);
				return;
			}
		}
		// =========================================================================
		// 【功能 5】來自 listAllReport.jsp 的請求 —— 刪除某一筆資料
		// =========================================================================
		if ("delete".equals(action)) {

			List<String> errorMsgs = new LinkedList<String>();
			req.setAttribute("errorMsgs", errorMsgs);

			/*************************** 1.接收請求參數 ***************************************/
			Integer reportId = Integer.valueOf(req.getParameter("reportId"));

			/*************************** 2.開始刪除資料 ***************************************/
			reportSvc.deleteMemberReport(reportId);

			/*************************** 3.刪除完成,準備轉交(Send the Success view) ***********/
			String url = "/memberreport/listAllReport.jsp"; // 刪除完畢刷回後台大表格
			RequestDispatcher successView = req.getRequestDispatcher(url);
			successView.forward(req, res);
		}
	}
}