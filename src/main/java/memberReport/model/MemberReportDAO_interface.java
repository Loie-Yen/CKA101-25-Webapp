package memberReport.model;

import java.util.List;

public interface MemberReportDAO_interface {

	    
	    // 1. 新增檢舉案 (前台會員送出表單、Servlet 上傳完檔案後呼叫)
	    public void insert(MemberReportVO memberReportVO);
	    
	    // 2. 更新審核結果 (後台管理員審核、判定違規點數時呼叫)
	    public void update(MemberReportVO memberReportVO);
	    
	    // 3. 刪除檢舉案 (通常留作測試或特殊管理用途)
	    public void delete(Integer reportId);
	    
	    // 4. 根據主鍵查詢單一案件 (管理員點擊清單看某一筆詳細內容、包含圖片路徑)
	    public MemberReportVO findByPrimaryKey(Integer reportId);
	    
	    // 5. 查詢所有檢舉案 (後台管理員一進入主頁看到的全部表格清單)
	    public List<MemberReportVO> getAll();
	

}
