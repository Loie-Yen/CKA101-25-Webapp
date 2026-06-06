package memberReport.model;

import java.util.List;

public class MemberReportService {

	// 大總管的左右手：宣告 DAO 介面變數
	private MemberReportDAO_interface dao;

	// 建構子：大總管一出生，就立刻雇用懂連線池、懂 SQL 的 MemberReportDAO 小弟
	public MemberReportService() {
		dao = new MemberReportJDBCDAO(); 
	}

	// =========================================================================
	// 【業務邏輯 1】會員送出新檢舉案 (前台網頁呼叫)
	// =========================================================================
	public MemberReportVO addMemberReport(Integer reporterId, Integer reportedId, 
			Integer reportCategory, String reportContent, String evidencePath) {

		// 1. 準備一個空籃子 (VO)，把前端傳過來的資料統統裝進去
		MemberReportVO memberReportVO = new MemberReportVO();
		
		memberReportVO.setReporterId(reporterId);
		memberReportVO.setReportedId(reportedId);
		memberReportVO.setReportCategory(reportCategory);
		memberReportVO.setReportContent(reportContent);
		memberReportVO.setEvidencePath(evidencePath); // 圖片在伺服器存檔後的路徑

		// 2. 指派 DAO 小弟把這一籃資料轟進 MySQL 資料庫
		dao.insert(memberReportVO);

		// 3. 回傳這個裝滿資料的物件 (方便 Servlet 之後要做畫面重導向或顯示成功訊息)
		return memberReportVO;
	}

	// =========================================================================
		// 【業務邏輯 2】管理員審核檢舉案 (後台網頁呼叫) —— ✅ 安全防禦升級版
		// =========================================================================
		public MemberReportVO jombackProcessReport(Integer reportId, Integer employeeId, 
				Integer reportStatus, String adminNote, Integer violationPoints) {

			// 1. 因為是更新「既有的舊案件」，先用 PK 把這筆檢舉案從資料庫撈出來
			MemberReportVO memberReportVO = dao.findByPrimaryKey(reportId);

			// 💡 關鍵修改：先檢查 memberReportVO 是不是 null，確定有這筆案子才動手改
			if (memberReportVO != null) {
				// 2. 把管理員在後台審核、勾選、寫下的全新結果覆蓋進去
				memberReportVO.setEmployeeId(employeeId);
				memberReportVO.setReportStatus(reportStatus);     // 狀態改為 2:成立 或 3:不成立
				memberReportVO.setAdminNote(adminNote);           // 審核備註
				memberReportVO.setViolationPoints(violationPoints); // 判定扣幾點

				// 3. 指派 DAO 小弟去執行 UPDATE 寫回資料庫
				dao.update(memberReportVO);
			} else {
				// 如果不幸被別人先刪掉了，列印出警告，並直接回傳 null 讓 Servlet 知道處理失敗
				System.err.println("⚠️ 警告：案號 " + reportId + " 已不存在於資料庫，無法進行審核！");
				return null;
			}

			return memberReportVO;
		}
	// =========================================================================
	// 【業務邏輯 3】看單一案件的詳細內容 (後台點擊某一列時呼叫)
	// =========================================================================
	public MemberReportVO getOneMemberReport(Integer reportId) {
		return dao.findByPrimaryKey(reportId);
	}

	// =========================================================================
	// 【業務邏輯 4】列出所有檢舉案 (後台管理首頁表格呼叫)
	// =========================================================================
	public List<MemberReportVO> getAll() {
		return dao.getAll();
	}

	// =========================================================================
	// 【業務邏輯 5】刪除檢舉案 (特殊特殊功能或測試清除資料用)
	// =========================================================================
	public void deleteMemberReport(Integer reportId) {
		dao.delete(reportId);
	}
}