package memberReport.model;


import java.io.Serializable;
import java.sql.Timestamp;

public class MemberReportVO implements Serializable {
	    private static final long serialVersionUID = 1L;

	    // 1. 檢舉案編號 (主鍵)
	    private Integer reportId;
	    
	    // 2. 檢舉者編號 (外來鍵)
	    private Integer reporterId;
	    
	    // 3. 被檢舉者編號 (外來鍵)
	    private Integer reportedId;
	    
	    // 4. 審核員員工編號 (外來鍵，可為 null)
	    private Integer employeeId;
	    
	    // 5. 檢舉類別 (0:騷擾, 1:內容不實, 2:私下交易, 3:其他)
	    private Integer reportCategory;
	    
	    // 6. 檢舉詳細描述
	    private String reportContent;
	    
	    // 7. 證據截圖路徑 (Servlet 上傳檔案後存進來的路徑)
	    private String evidencePath;
	    
	    // 8. 處理狀態 (0:待處理, 1:處理中, 2:成立, 3:不成立)
	    private Integer reportStatus;
	    
	    // 9. 管理員處理備註
	    private String adminNote;
	    
	    // 10. 檢舉送出時間
	    private Timestamp createdAt;
	    
	    // 11. 審核完成時間
	    private Timestamp processedAt;
	    
	    // 12. 此案判定違規點數
	    private Integer violationPoints;

		public MemberReportVO() {
			super();
			// TODO Auto-generated constructor stub
		}

		public MemberReportVO(Integer reportId, Integer reporterId, Integer reportedId, Integer employeeId,
				Integer reportCategory, String reportContent, String evidencePath, Integer reportStatus,
				String adminNote, Timestamp createdAt, Timestamp processedAt, Integer violationPoints) {
			super();
			this.reportId = reportId;
			this.reporterId = reporterId;
			this.reportedId = reportedId;
			this.employeeId = employeeId;
			this.reportCategory = reportCategory;
			this.reportContent = reportContent;
			this.evidencePath = evidencePath;
			this.reportStatus = reportStatus;
			this.adminNote = adminNote;
			this.createdAt = createdAt;
			this.processedAt = processedAt;
			this.violationPoints = violationPoints;
		}

		public Integer getReportId() {
			return reportId;
		}

		public void setReportId(Integer reportId) {
			this.reportId = reportId;
		}

		public Integer getReporterId() {
			return reporterId;
		}

		public void setReporterId(Integer reporterId) {
			this.reporterId = reporterId;
		}

		public Integer getReportedId() {
			return reportedId;
		}

		public void setReportedId(Integer reportedId) {
			this.reportedId = reportedId;
		}

		public Integer getEmployeeId() {
			return employeeId;
		}

		public void setEmployeeId(Integer employeeId) {
			this.employeeId = employeeId;
		}

		public Integer getReportCategory() {
			return reportCategory;
		}

		public void setReportCategory(Integer reportCategory) {
			this.reportCategory = reportCategory;
		}

		public String getReportContent() {
			return reportContent;
		}

		public void setReportContent(String reportContent) {
			this.reportContent = reportContent;
		}

		public String getEvidencePath() {
			return evidencePath;
		}

		public void setEvidencePath(String evidencePath) {
			this.evidencePath = evidencePath;
		}

		public Integer getReportStatus() {
			return reportStatus;
		}

		public void setReportStatus(Integer reportStatus) {
			this.reportStatus = reportStatus;
		}

		public String getAdminNote() {
			return adminNote;
		}

		public void setAdminNote(String adminNote) {
			this.adminNote = adminNote;
		}

		public Timestamp getCreatedAt() {
			return createdAt;
		}

		public void setCreatedAt(Timestamp createdAt) {
			this.createdAt = createdAt;
		}

		public Timestamp getProcessedAt() {
			return processedAt;
		}

		public void setProcessedAt(Timestamp processedAt) {
			this.processedAt = processedAt;
		}

		public Integer getViolationPoints() {
			return violationPoints;
		}

		public void setViolationPoints(Integer violationPoints) {
			this.violationPoints = violationPoints;
		}

}
