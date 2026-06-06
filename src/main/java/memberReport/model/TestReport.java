package memberReport.model;

public class TestReport {
    public static void main(String[] args) {
        MemberReportJDBCDAO dao = new MemberReportJDBCDAO();

        // 1. 測試新增功能
        MemberReportVO vo = new MemberReportVO();
        vo.setReporterId(1); // 假設有這個會員
        vo.setReportedId(2); // 假設有這個被檢舉人
        vo.setReportCategory(2);
        vo.setReportContent("這傢伙在聊天室罵我！");
        vo.setEvidencePath("C:/uploads/proof.jpg");

        // 執行 insert
        dao.insert(vo);
        System.out.println("🎉 新增成功！請去資料庫重新整理看看有沒有資料！");
    }
}
